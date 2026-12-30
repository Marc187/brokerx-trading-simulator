package com.brokerx.matchingservice.adapters;

import com.brokerx.matchingservice.domain.TradeEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.backoff.FixedBackOff;

@Component
@ConditionalOnProperty(name = "brokerx.events.enabled", havingValue = "true")
public class RejectionConsumer {
  private final JdbcTemplate db;
  private final ObjectMapper mapper;

  public RejectionConsumer(JdbcTemplate db, ObjectMapper mapper) {
    this.db = db;
    this.mapper = mapper;
  }

  @KafkaListener(topics = "brokerx.rejected.v1", groupId = "brokerx-matching-v1")
  @Transactional
  public void reject(String payload) throws Exception {
    var trade = mapper.readValue(payload, TradeEvent.class);
    boolean voided =
        Boolean.TRUE.equals(
            db.queryForObject(
                """
        SELECT voided_at IS NOT NULL FROM trades
        WHERE id=? AND buy_order_id=? AND sell_order_id=? AND symbol=? AND price=? AND quantity=?
        FOR UPDATE
        """,
                Boolean.class,
                trade.tradeId(),
                trade.buyOrderId(),
                trade.sellOrderId(),
                trade.symbol(),
                trade.price(),
                trade.quantity()));
    if (voided) return;

    // One deterministic lock order even if another trade involves the same two orders.
    var orders =
        db.queryForList(
            """
        SELECT order_id FROM orders_working
        WHERE (order_id=? AND side='BUY' AND account_id=?)
           OR (order_id=? AND side='SELL' AND account_id=?)
        ORDER BY order_id FOR UPDATE
        """,
            UUID.class,
            trade.buyOrderId(),
            trade.buyerAccountId(),
            trade.sellOrderId(),
            trade.sellerAccountId());
    if (orders.size() != 2)
      throw new IllegalStateException("Settlement rejection does not match both orders");

    // The book records matched quantities. Never reintroduce rejected liquidity or undo later
    // matches.
    db.update(
        """
        UPDATE orders_working SET status='CANCELED'
        WHERE order_id IN (?,?) AND status IN ('WORKING','PARTIALLY_FILLED')
          AND remaining_quantity>0
        """,
        trade.buyOrderId(),
        trade.sellOrderId());
    db.update("UPDATE trades SET voided_at=now() WHERE id=?", trade.tradeId());
  }

  @Bean
  static DefaultErrorHandler rejectionErrors() {
    var handler = new DefaultErrorHandler(new FixedBackOff(2000, FixedBackOff.UNLIMITED_ATTEMPTS));
    handler.setClassifications(java.util.Map.of(Exception.class, true), true);
    return handler;
  }
}
