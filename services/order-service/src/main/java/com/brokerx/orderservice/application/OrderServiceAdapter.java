package com.brokerx.orderservice.application;

import com.brokerx.orderservice.adapters.in.web.forms.ExecutionReportRequest;
import com.brokerx.orderservice.domain.Order;
import com.brokerx.orderservice.domain.OrderStatus;
import com.brokerx.orderservice.ports.in.OrderService;
import com.brokerx.orderservice.ports.in.PreTradeChecks;
import com.brokerx.orderservice.ports.in.dto.OrderCommand;
import com.brokerx.orderservice.ports.in.dto.OrderDTO;
import com.brokerx.orderservice.ports.in.dto.OrderResponse;
import com.brokerx.orderservice.ports.out.MatchingService;
import com.brokerx.orderservice.ports.out.OrderRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderServiceAdapter implements OrderService {

  private final OrderRepository orderRepository;
  private final PreTradeChecks preTradeChecks;
  private final MatchingService matchingService;

  public OrderServiceAdapter(
      OrderRepository orderRepository,
      PreTradeChecks preTradeChecks,
      MatchingService matchingService) {
    this.orderRepository = orderRepository;
    this.preTradeChecks = preTradeChecks;
    this.matchingService = matchingService;
  }

  @Override
  public OrderResponse placeOrder(OrderCommand orderCommand) {

    // Idempotency
    Optional<Order> existingOrder =
        orderRepository.findByAccountIdAndClientOrderId(
            orderCommand.accountId(), orderCommand.clientOrderId());
    if (existingOrder.isPresent()) {
      Order order = existingOrder.get();
      return new OrderResponse(order.getId(), order.getStatus(), null);
    }

    Order order =
        Order.create(
            orderCommand.clientOrderId(),
            orderCommand.accountId(),
            orderCommand.symbol(),
            orderCommand.side(),
            orderCommand.orderType(),
            orderCommand.tif(),
            orderCommand.quantity(),
            orderCommand.limitPrice());

    try {
      preTradeChecks.assertValid(orderCommand);

    } catch (PreTradeChecks.PreTradeException ex) {
      order.setStatus(OrderStatus.REJECTED);
      order = orderRepository.save(order);
      return new OrderResponse(order.getId(), order.getStatus(), ex.getMessage());
    }

    order.setStatus(OrderStatus.WORKING);
    order = orderRepository.save(order);

    // A failed HTTP response cannot undo a fill that Matching already committed.
    try {
      matchingService.enqueueForMatching(order);
    } catch (RuntimeException ex) {
      throw new MatchingOutcomeUnknown(order.getId(), ex);
    }
    return new OrderResponse(order.getId(), order.getStatus(), null);
  }

  public static final class MatchingOutcomeUnknown extends RuntimeException {
    public final UUID orderId;

    public MatchingOutcomeUnknown(UUID orderId, Throwable cause) {
      super(
          "Matching outcome is unknown. Check order history before submitting another order.",
          cause);
      this.orderId = orderId;
    }
  }

  @Override
  public List<OrderDTO> getOrdersForAccountId(UUID accountId) {
    List<Order> orders = orderRepository.findByAccountId(accountId);

    return orders.stream().map(OrderDTO::fromDomain).toList();
  }

  @Transactional
  @Override
  public void updateOrderStatus(UUID orderId, OrderStatus newStatus) {
    Order order =
        orderRepository
            .lockById(orderId)
            .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

    OrderStatus oldStatus = order.getStatus();

    if (oldStatus == newStatus
        || oldStatus == OrderStatus.CANCELED
        || oldStatus == OrderStatus.FILLED) {
      return;
    }

    order.setStatus(newStatus);
    orderRepository.save(order);
  }

  @Transactional
  @Override
  public void recordExecutionReport(UUID orderId, ExecutionReportRequest report) {
    Order order =
        orderRepository
            .lockById(orderId)
            .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

    if (order.getStatus() == OrderStatus.CANCELED || order.getStatus() == OrderStatus.FILLED)
      return;
    order.setStatus(report.newStatus());
    order.setRemainingQuantity(report.remainingQuantity());
    orderRepository.save(order);
  }

  // Do not hold an Orders lock across HTTP: an in-flight fill may still call back to Orders.
  @Override
  public Cancellation cancel(UUID orderId, UUID accountId) {
    Order order =
        orderRepository
            .findById(orderId)
            .filter(o -> accountId.equals(o.getAccountId()))
            .orElse(null);
    if (order == null) return Cancellation.NOT_FOUND;
    if (order.getStatus() == OrderStatus.CANCELED) return Cancellation.CANCELED;
    if (order.getStatus() != OrderStatus.WORKING
        && order.getStatus() != OrderStatus.PARTIALLY_FILLED) return Cancellation.CONFLICT;
    try {
      // Remove liquidity first. A retry after a lost reply can repeat this step safely.
      if (!matchingService.cancel(orderId)) return Cancellation.CONFLICT;
    } catch (RuntimeException failure) {
      throw new MatchingOutcomeUnknown(orderId, failure);
    }
    return orderRepository.cancelRemaining(orderId, accountId)
        ? Cancellation.CANCELED
        : Cancellation.CONFLICT;
  }
}
