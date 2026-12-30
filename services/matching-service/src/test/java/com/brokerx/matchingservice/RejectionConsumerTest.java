package com.brokerx.matchingservice;

import static org.junit.jupiter.api.Assertions.*;

import com.brokerx.matchingservice.adapters.RejectionConsumer;
import com.brokerx.matchingservice.domain.TradeEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class RejectionConsumerTest {
  @Autowired JdbcTemplate db;
  @Autowired ObjectMapper json;
  final UUID trade = UUID.randomUUID(),
      buy = UUID.randomUUID(),
      sell = UUID.randomUUID(),
      buyer = UUID.randomUUID(),
      seller = UUID.randomUUID();

  @BeforeEach
  void seed() {
    db.update(
        """
      INSERT INTO trades(id,buy_order_id,sell_order_id,symbol,price,quantity,traded_at)
      VALUES (?,?,?,'ABC',40,3,now())
      """,
        trade,
        buy,
        sell);
    db.update(
        """
      INSERT INTO orders_working(order_id,client_order_id,account_id,symbol,side,type,tif,
        initial_quantity,remaining_quantity,limit_price,status)
      VALUES (?,gen_random_uuid(),?,'ABC','BUY','LIMIT','DAY',5,2,40,'PARTIALLY_FILLED'),
             (?,gen_random_uuid(),?,'ABC','SELL','LIMIT','DAY',3,0,40,'FILLED')
      """,
        buy,
        buyer,
        sell,
        seller);
  }

  String payload(UUID sellerId) throws Exception {
    return json.writeValueAsString(
        new TradeEvent(
            trade,
            buy,
            sell,
            buyer,
            sellerId,
            "ABC",
            BigDecimal.valueOf(40),
            3,
            2,
            0,
            Instant.now()));
  }

  @Test
  void rejectionCancelsOnlyRemainingLiquidityAndReplayDoesNotReopenIt() throws Exception {
    var consumer = new RejectionConsumer(db, json);
    var message = payload(seller);
    consumer.reject(message);
    consumer.reject(message);
    assertEquals(
        1,
        db.queryForObject(
            "SELECT count(*) FROM trades WHERE id=? AND voided_at IS NOT NULL",
            Integer.class,
            trade));
    assertEquals(
        1,
        db.queryForObject(
            "SELECT count(*) FROM orders_working WHERE order_id=? AND status='CANCELED' AND remaining_quantity=2",
            Integer.class,
            buy));
    assertEquals(
        1,
        db.queryForObject(
            "SELECT count(*) FROM orders_working WHERE order_id=? AND status='FILLED' AND remaining_quantity=0",
            Integer.class,
            sell));
  }

  @Test
  void wrongAccountCannotVoidTrade() throws Exception {
    var consumer = new RejectionConsumer(db, json);
    var message = payload(UUID.randomUUID());
    assertThrows(IllegalStateException.class, () -> consumer.reject(message));
    assertEquals(
        0,
        db.queryForObject(
            "SELECT count(*) FROM trades WHERE id=? AND voided_at IS NOT NULL",
            Integer.class,
            trade));
    assertEquals(
        "PARTIALLY_FILLED",
        db.queryForObject("SELECT status FROM orders_working WHERE order_id=?", String.class, buy));
  }
}
