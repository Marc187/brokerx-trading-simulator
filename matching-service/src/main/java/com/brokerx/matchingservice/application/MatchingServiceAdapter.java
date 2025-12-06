package com.brokerx.matchingservice.application;

import com.brokerx.matchingservice.domain.*;
import com.brokerx.matchingservice.ports.in.MatchingService;
import com.brokerx.matchingservice.ports.in.dto.OrderDTO;
import com.brokerx.matchingservice.ports.out.OrderService;
import com.brokerx.matchingservice.ports.out.OrderWorkingRepository;
import com.brokerx.matchingservice.ports.out.TradeRepository;
import com.brokerx.matchingservice.ports.out.WalletService;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MatchingServiceAdapter implements MatchingService {

    private final OrderWorkingRepository orderWorkingRepository;
    private final TradeRepository tradeRepository;
    private final OrderService orderService;
    private final WalletService walletService;

    public MatchingServiceAdapter(
            OrderWorkingRepository orderWorkingRepository,
            TradeRepository tradeRepository,
            OrderService orderService,
            WalletService walletService) {

        this.orderService = orderService;
        this.walletService = walletService;
        this.orderWorkingRepository = orderWorkingRepository;
        this.tradeRepository = tradeRepository;
    }

    @Transactional
    public void accept(OrderDTO orderDTO) {

        // 0) Simple validation : we do not support MARKET + DAY
        if (orderDTO.type() == OrderType.MARKET && orderDTO.tif() == TIF.DAY) {
            // Hard reject, no trade
            orderService.updateOrderStatus(orderDTO.id(), OrderStatus.REJECTED);
            throw new IllegalArgumentException(
                    "MARKET orders must be IOC or FOK. TIF=DAY is not supported.");
        }

        // 1) FOK pre check (all-or-nothing)
        if (orderDTO.tif() == TIF.FOK) {
            Optional<OrderWorking> topOpp =
                    (orderDTO.side() == Side.BUY)
                            ? ((orderDTO.type() == OrderType.MARKET)
                            ? orderWorkingRepository.lockBestAskAny(orderDTO.symbol())
                            : orderWorkingRepository.lockBestAskUpToPrice(
                            orderDTO.symbol(), orderDTO.limitPrice()))
                            : ((orderDTO.type() == OrderType.MARKET)
                            ? orderWorkingRepository.lockBestBidAny(orderDTO.symbol())
                            : orderWorkingRepository.lockBestBidDownToPrice(
                            orderDTO.symbol(), orderDTO.limitPrice()));

            if (topOpp.isEmpty()
                    || topOpp.get().getRemainingQuantity() < orderDTO.remainingQuantity()) {
                // No trade at all -> just cancel
                orderService.updateOrderStatus(orderDTO.id(), OrderStatus.CANCELED);
                throw new FokNotFilledException(); // reject without saving the taker
            }
        }

        // 2) Insert taker in order_book
        OrderWorking order =
                new OrderWorking(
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
                        orderDTO.createdAt());

        orderWorkingRepository.save(order);

        // 3) Call order service and set to WORKING (no trade here, just state change)
        orderService.updateOrderStatus(order.getOrderId(), OrderStatus.WORKING);

        // 4) Matching loop – always use order.getRemainingQuantity()
        while (order.getRemainingQuantity() > 0) {

            Optional<OrderWorking> bestOpt;
            if (order.getSide() == Side.BUY) {
                bestOpt =
                        (order.getType() == OrderType.MARKET)
                                ? orderWorkingRepository.lockBestAskAny(order.getSymbol())
                                : orderWorkingRepository.lockBestAskUpToPrice(
                                order.getSymbol(), order.getLimitPrice());
            } else { // SELL
                bestOpt =
                        (order.getType() == OrderType.MARKET)
                                ? orderWorkingRepository.lockBestBidAny(order.getSymbol())
                                : orderWorkingRepository.lockBestBidDownToPrice(
                                order.getSymbol(), order.getLimitPrice());
            }

            if (bestOpt.isEmpty()) {
                // no more liquidity
                break;
            }

            OrderWorking bestOrder = bestOpt.get();

            long tradeQuantity =
                    Math.min(order.getRemainingQuantity(), bestOrder.getRemainingQuantity());
            if (tradeQuantity <= 0) {
                break;
            }

            // Safety: resting (maker) must have a price
            BigDecimal tradePrice = bestOrder.getLimitPrice();
            if (tradePrice == null) {
                throw new IllegalStateException(
                        "Order book should not contain MARKET orders as resting liquidity");
            }

            UUID buyOrderId =
                    (order.getSide() == Side.BUY) ? order.getOrderId() : bestOrder.getOrderId();
            UUID sellOrderId =
                    (order.getSide() == Side.SELL) ? order.getOrderId() : bestOrder.getOrderId();
            UUID buyerAccountId =
                    (order.getSide() == Side.BUY) ? order.getAccountId() : bestOrder.getAccountId();
            UUID sellerAccountId =
                    (order.getSide() == Side.SELL) ? order.getAccountId() : bestOrder.getAccountId();

            Trade trade =
                    Trade.create(
                            buyOrderId,
                            sellOrderId,
                            order.getSymbol(),
                            tradePrice,
                            tradeQuantity);
            tradeRepository.save(trade);

            // Move cash & positions
            walletService.applyFill(trade, buyerAccountId, sellerAccountId);

            // Update in-memory / DB order state (remaining qty, status)
            order.applyFill(tradeQuantity);
            bestOrder.applyFill(tradeQuantity);

            orderWorkingRepository.save(order);
            orderWorkingRepository.save(bestOrder);

            // --- Execution reports are the *only* way we inform OrderService about fills ---
            orderService.sendExecutionReport(
                    order.getOrderId(),
                    trade.getId(),
                    trade.getPrice(),
                    trade.getQuantity(),
                    order.getRemainingQuantity(),
                    order.getStatus()); // NEW / PARTIALLY_FILLED / FILLED…

            orderService.sendExecutionReport(
                    bestOrder.getOrderId(),
                    trade.getId(),
                    trade.getPrice(),
                    trade.getQuantity(),
                    bestOrder.getRemainingQuantity(),
                    bestOrder.getStatus());

            // We do NOT call updateOrderStatus(FILLED) here anymore.
            // The OrderService should derive the final status from the execution reports.

            if (order.getRemainingQuantity() == 0) {
                // taker fully filled: status should already be FILLED (or equivalent) via applyFill
                break;
            }

            // maker may be fully filled as well; we keep it in the book with remaining=0
            // or your cleanup logic can remove it in a separate process if you want.
        }

        // 5) TIF handling for remaining quantity (no extra trade here, only status change)

        // IOC : any leftover quantity must be canceled
        if (orderDTO.tif() == TIF.IOC && order.getRemainingQuantity() > 0) {
            order.setStatus(OrderStatus.CANCELED);
            orderWorkingRepository.save(order);
            orderService.updateOrderStatus(order.getOrderId(), OrderStatus.CANCELED);
        }
        // MARKET (IOC or FOK) with remaining qty after matching -> cancel the rest
        else if (orderDTO.type() == OrderType.MARKET && order.getRemainingQuantity() > 0) {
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
