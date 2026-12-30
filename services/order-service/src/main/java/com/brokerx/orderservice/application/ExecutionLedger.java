package com.brokerx.orderservice.application;

import com.brokerx.orderservice.domain.Order;
import com.brokerx.orderservice.domain.OrderStatus;
import com.brokerx.orderservice.domain.Side;
import com.brokerx.orderservice.ports.out.OrderRepository;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ExecutionLedger {
  private final OrderRepository orders;
  private final JdbcTemplate db;
  private final ApplicationEventPublisher events;

  public record Updated(UUID accountId) {}

  @Transactional
  public void settle(
      UUID tradeId,
      UUID buyOrderId,
      UUID sellOrderId,
      UUID buyerAccountId,
      UUID sellerAccountId,
      String symbol,
      BigDecimal price,
      long quantity) {
    var buy = lock(buyOrderId);
    var sell = lock(sellOrderId);
    if (buy.getSide() != Side.BUY
        || sell.getSide() != Side.SELL
        || !buy.getAccountId().equals(buyerAccountId)
        || !sell.getAccountId().equals(sellerAccountId)
        || !buy.getSymbol().equals(symbol)
        || !sell.getSymbol().equals(symbol)) {
      throw new IllegalArgumentException("Settlement does not match order identities");
    }
    apply(buy, tradeId, price, quantity);
    apply(sell, tradeId, price, quantity);
  }

  @Transactional
  public void report(UUID orderId, UUID tradeId, BigDecimal price, long quantity) {
    apply(lock(orderId), tradeId, price, quantity);
  }

  private Order lock(UUID orderId) {
    return orders
        .lockById(orderId)
        .orElseThrow(() -> new IllegalArgumentException("Unknown order"));
  }

  private void apply(Order order, UUID tradeId, BigDecimal price, long quantity) {
    var previous =
        db.queryForList(
            "SELECT order_id FROM execution_notifications WHERE trade_id=? AND side=?",
            UUID.class,
            tradeId,
            order.getSide().name());
    if (!previous.isEmpty()) {
      if (!previous.getFirst().equals(order.getId()))
        throw new IllegalStateException("Conflicting trade identity");
      return;
    }
    if (quantity <= 0
        || quantity > order.getRemainingQuantity()
        || order.getStatus() == OrderStatus.REJECTED) {
      throw new IllegalArgumentException("Invalid execution quantity or state");
    }
    // Apply settled deltas, not snapshots that may include other pending executions.
    long remaining = order.getRemainingQuantity() - quantity;
    order.setRemainingQuantity(remaining);
    if (order.getStatus() != OrderStatus.CANCELED)
      order.setStatus(remaining == 0 ? OrderStatus.FILLED : OrderStatus.PARTIALLY_FILLED);
    orders.save(order);

    // Serialize cursor allocation per account so an earlier cursor cannot commit last.
    db.queryForList(
        "SELECT pg_advisory_xact_lock(?)", order.getAccountId().getMostSignificantBits());
    db.update(
        """
      INSERT INTO execution_notifications(trade_id, order_id, account_id, symbol, side,
        price, quantity, remaining_quantity, status) VALUES (?,?,?,?,?,?,?,?,?)
      """,
        tradeId,
        order.getId(),
        order.getAccountId(),
        order.getSymbol(),
        order.getSide().name(),
        price,
        quantity,
        remaining,
        order.getStatus().name());
    events.publishEvent(new Updated(order.getAccountId()));
  }
}
