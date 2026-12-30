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

  public enum Outcome {
    SETTLED,
    REJECTED
  }

  public record Updated(UUID accountId) {}

  @Transactional
  public void resolve(
      Outcome outcome,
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
    apply(buy, tradeId, price, quantity, outcome);
    apply(sell, tradeId, price, quantity, outcome);
  }

  @Transactional
  public void report(UUID orderId, UUID tradeId, BigDecimal price, long quantity) {
    apply(lock(orderId), tradeId, price, quantity, Outcome.SETTLED);
  }

  private Order lock(UUID orderId) {
    return orders
        .lockById(orderId)
        .orElseThrow(() -> new IllegalArgumentException("Unknown order"));
  }

  private void apply(Order order, UUID tradeId, BigDecimal price, long quantity, Outcome outcome) {
    var previous =
        db.query(
            "SELECT order_id, outcome, quantity, price FROM execution_notifications WHERE trade_id=? AND side=?",
            (row, index) ->
                order.getId().equals(row.getObject("order_id", UUID.class))
                    && outcome.name().equals(row.getString("outcome"))
                    && quantity == row.getLong("quantity")
                    && price.compareTo(row.getBigDecimal("price")) == 0,
            tradeId,
            order.getSide().name());
    if (!previous.isEmpty()) {
      if (!previous.getFirst()) throw new IllegalStateException("Conflicting trade identity");
      return;
    }
    if (quantity <= 0
        || quantity > order.getRemainingQuantity()
        || order.getStatus() == OrderStatus.REJECTED) {
      throw new IllegalArgumentException("Invalid execution quantity or state");
    }
    // Apply settled deltas, not snapshots that may include other pending executions.
    long remaining = order.getRemainingQuantity();
    if (outcome == Outcome.REJECTED) {
      // Void this match and cancel the resting remainder. Other in-flight fills may still settle.
      order.setStatus(OrderStatus.CANCELED);
    } else {
      remaining -= quantity;
      order.setRemainingQuantity(remaining);
      if (order.getStatus() != OrderStatus.CANCELED)
        order.setStatus(remaining == 0 ? OrderStatus.FILLED : OrderStatus.PARTIALLY_FILLED);
    }
    orders.save(order);

    // Serialize cursor allocation per account so an earlier cursor cannot commit last.
    db.queryForList(
        "SELECT pg_advisory_xact_lock(?)", order.getAccountId().getMostSignificantBits());
    db.update(
        """
      INSERT INTO execution_notifications(trade_id, order_id, account_id, symbol, side,
        price, quantity, remaining_quantity, status, outcome) VALUES (?,?,?,?,?,?,?,?,?,?)
      """,
        tradeId,
        order.getId(),
        order.getAccountId(),
        order.getSymbol(),
        order.getSide().name(),
        price,
        quantity,
        remaining,
        order.getStatus().name(),
        outcome.name());
    events.publishEvent(new Updated(order.getAccountId()));
  }
}
