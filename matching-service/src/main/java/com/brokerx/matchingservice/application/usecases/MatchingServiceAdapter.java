package com.brokerx.matchingservice.application.usecases;

import com.brokerx.matchingservice.domain.*;
import com.brokerx.matchingservice.ports.in.MatchingService;
import com.brokerx.matchingservice.ports.in.dto.OrderDTO;
import com.brokerx.matchingservice.ports.out.OrderService;
import com.brokerx.matchingservice.ports.out.OrderWorkingRepository;
import com.brokerx.matchingservice.ports.out.TradeRepository;
import com.brokerx.matchingservice.ports.out.WalletService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Service
public class MatchingServiceAdapter implements MatchingService {

    private final OrderWorkingRepository orderWorkingRepository;
    private final TradeRepository tradeRepository;
    private final OrderService orderService;
    private final WalletService walletService;

    public MatchingServiceAdapter(OrderWorkingRepository orderWorkingRepository, TradeRepository tradeRepository, OrderService orderService, WalletService walletService) {
        this.orderService = orderService;
        this.walletService = walletService;
        this.orderWorkingRepository = orderWorkingRepository;
        this.tradeRepository = tradeRepository;
    }

    @Transactional
    public void accept(OrderDTO orderDTO) {
        // Check Fill or kill
        if (orderDTO.tif() == TIF.FOK) {
            Optional<OrderWorking> topOpp = (orderDTO.side() == Side.BUY)
                    ? ((orderDTO.type() == OrderType.MARKET)
                    ? orderWorkingRepository.lockBestAskAny(orderDTO.symbol())
                    : orderWorkingRepository.lockBestAskUpToPrice(orderDTO.symbol(), orderDTO.limitPrice()))
                    : ((orderDTO.type() == OrderType.MARKET)
                    ? orderWorkingRepository.lockBestBidAny(orderDTO.symbol())
                    : orderWorkingRepository.lockBestBidDownToPrice(orderDTO.symbol(), orderDTO.limitPrice()));

            if (topOpp.isEmpty() || topOpp.get().getRemainingQuantity() < orderDTO.remainingQuantity()) {
                orderService.updateOrderStatus(orderDTO.id(), OrderStatus.CANCELED);
                throw new FokNotFilledException(); // reject without saving the taker
            }
        }

        // Insert order_book row
        OrderWorking order = new OrderWorking(
                orderDTO.id(),
                orderDTO.clientOrderId(),
                orderDTO.accountId(),
                orderDTO.symbol(),
                orderDTO.side(),
                orderDTO.type(),
                orderDTO.tif(),
                orderDTO.initialQuantity(),
                orderDTO.remainingQuantity(),
                orderDTO.limitPrice(),
                orderDTO.status(),
                orderDTO.createdAt()
        );

        orderWorkingRepository.save(order);

        // Call order service and set to WORKING
        orderService.updateOrderStatus(order.getOrderId(), OrderStatus.WORKING);

        // Loop until no more quantity remaining
        long remaining = order.getRemainingQuantity();
        while (remaining > 0) {

            Optional<OrderWorking> bestOpt;
            if (order.getSide() == Side.BUY) {
                bestOpt = (order.getType() == OrderType.MARKET)
                        ? orderWorkingRepository.lockBestAskAny(order.getSymbol())
                        : orderWorkingRepository.lockBestAskUpToPrice(order.getSymbol(), order.getLimitPrice());
            } else { // SELL
                bestOpt = (order.getType() == OrderType.MARKET)
                        ? orderWorkingRepository.lockBestBidAny(order.getSymbol())
                        : orderWorkingRepository.lockBestBidDownToPrice(order.getSymbol(), order.getLimitPrice());
            }

            if (bestOpt.isEmpty()) break;
            OrderWorking bestOrder = bestOpt.get();

            long tradeQuantity = Math.min(remaining, bestOrder.getRemainingQuantity());

            if (tradeQuantity <= 0) break;

            // Create trade execution
            BigDecimal tradePrice = bestOrder.getLimitPrice();

            UUID buyOrderId = (order.getSide() == Side.BUY) ? order.getOrderId() : bestOrder.getOrderId();
            UUID sellOrderId = (order.getSide() == Side.SELL) ? order.getOrderId() : bestOrder.getOrderId();
            UUID buyerAccountId   = (order.getSide() == Side.BUY) ? order.getAccountId() : bestOrder.getAccountId();
            UUID sellerAccountId  = (order.getSide() == Side.SELL) ? order.getAccountId() : bestOrder.getAccountId();

            Trade trade = Trade.create(buyOrderId, sellOrderId, order.getSymbol(), tradePrice, tradeQuantity);
            tradeRepository.save(trade);

            // Apply fill to wallet
            walletService.applyFill(trade, buyerAccountId, sellerAccountId);

            // Update both orders
            order.applyFill(tradeQuantity);
            bestOrder.applyFill(tradeQuantity);

            orderWorkingRepository.save(order);
            orderWorkingRepository.save(bestOrder);

            // Call order-service (execution-report) for both orders
            orderService.sendExecutionReport(order.getOrderId(), trade.getId(), trade.getPrice(), trade.getQuantity(), order.getRemainingQuantity(), order.getStatus());
            orderService.sendExecutionReport(bestOrder.getOrderId(), trade.getId(), trade.getPrice(), trade.getQuantity(), bestOrder.getRemainingQuantity(), bestOrder.getStatus());

            remaining -= tradeQuantity;

            if (bestOrder.getRemainingQuantity() == 0) {
                bestOrder.setStatus(OrderStatus.FILLED);
                orderWorkingRepository.save(bestOrder);
                orderService.updateOrderStatus(bestOrder.getOrderId(), OrderStatus.FILLED);
            }

            if (remaining == 0) {
                order.setStatus(OrderStatus.FILLED);
                orderWorkingRepository.save(order);
                orderService.updateOrderStatus(order.getOrderId(), OrderStatus.FILLED);
                break;
            }
        }

        // TIF handling
        if (orderDTO.tif() == TIF.IOC && remaining > 0) {
            order.setStatus(OrderStatus.CANCELED);
            orderWorkingRepository.save(order);
            orderService.updateOrderStatus(order.getOrderId(), OrderStatus.CANCELED);
        }
    }

    public static class FokNotFilledException extends RuntimeException {
        public FokNotFilledException() {
            super("Fill-or-Kill order was not completely filled");
        }
    }
}
