package com.brokerx.orderservice;

import static org.assertj.core.api.Assertions.*;

import com.brokerx.orderservice.adapters.in.SettlementConsumer;
import com.brokerx.orderservice.adapters.in.web.NotificationController;
import com.brokerx.orderservice.adapters.in.web.NotificationController.Notification;
import com.brokerx.orderservice.application.ExecutionLedger;
import com.brokerx.orderservice.domain.*;
import com.brokerx.orderservice.ports.out.OrderRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.Jwt;

@SpringBootTest
class ExecutionLedgerTest {
  @Autowired ExecutionLedger ledger;
  @Autowired JdbcTemplate db;
  @Autowired OrderRepository orders;
  @Autowired ObjectMapper mapper;
  @Autowired NotificationController notifications;

  final UUID trade = UUID.randomUUID();
  final Order buy = order(Side.BUY, 3);
  final Order sell = order(Side.SELL, 2);

  static Order order(Side side, long quantity) {
    var o =
        Order.create(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "AAPL",
            side,
            OrderType.LIMIT,
            TIF.DAY,
            quantity,
            BigDecimal.TEN);
    o.setStatus(OrderStatus.WORKING);
    return o;
  }

  static Jwt user(Order o) {
    return Jwt.withTokenValue("test")
        .header("alg", "none")
        .subject(o.getAccountId().toString())
        .build();
  }

  @BeforeEach
  void setup() {
    orders.save(buy);
    orders.save(sell);
  }

  @AfterEach
  void cleanup() {
    db.update("DELETE FROM execution_notifications WHERE trade_id=?", trade);
    db.update("DELETE FROM orders WHERE id IN (?,?)", buy.getId(), sell.getId());
  }

  @Test
  void duplicateSettlementAfterPartialCancellationWakesOnlyTheCorrectAccount() throws Exception {
    orders.cancelRemaining(buy.getId(), buy.getAccountId());
    var consumer = new SettlementConsumer(mapper, ledger);
    var payload =
        """
      {"tradeId":"%s","buyOrderId":"%s","sellOrderId":"%s","buyerAccountId":"%s","sellerAccountId":"%s",
       "symbol":"AAPL","price":10,"quantity":2,"buyRemaining":1,"sellRemaining":0,"tradedAt":"2025-12-01T00:00:00Z"}
      """
            .formatted(trade, buy.getId(), sell.getId(), buy.getAccountId(), sell.getAccountId());
    var waiting = notifications.notifications(user(buy), 0, 10);
    var stranger = notifications.notifications(user(order(Side.BUY, 1)), 0, 10);
    assertThat(waiting.hasResult()).isFalse();
    consumer.receive(payload);
    consumer.receive(payload);
    var b = orders.findById(buy.getId()).orElseThrow();
    assertThat(b.getStatus()).isEqualTo(OrderStatus.CANCELED);
    assertThat(b.getRemainingQuantity()).isEqualTo(1);
    assertThat(orders.findById(sell.getId()).orElseThrow().getStatus())
        .isEqualTo(OrderStatus.FILLED);
    assertThat(stranger.hasResult()).isFalse();
    var receipt = (Notification) ((java.util.List<?>) waiting.getResult()).getFirst();
    assertThat(receipt.orderId()).isEqualTo(buy.getId());
    assertThat(notifications.notifications(user(buy), receipt.id(), 0).getResult())
        .isEqualTo(java.util.List.of());
    assertThat(
            db.queryForObject(
                "SELECT count(*) FROM execution_notifications WHERE trade_id=?",
                Integer.class,
                trade))
        .isEqualTo(2);
  }

  @Test
  void failedSellerRollsBackBuyerAndSuppressesNotifications() {
    var waiting = notifications.notifications(user(buy), 0, 10);
    assertThatThrownBy(
            () ->
                ledger.settle(
                    trade,
                    buy.getId(),
                    sell.getId(),
                    buy.getAccountId(),
                    sell.getAccountId(),
                    "AAPL",
                    BigDecimal.TEN,
                    3))
        .isInstanceOf(IllegalArgumentException.class);
    assertThat(orders.findById(buy.getId()).orElseThrow().getRemainingQuantity()).isEqualTo(3);
    assertThat(notifications.notifications(user(buy), 0, 0).getResult())
        .isEqualTo(java.util.List.of());
    assertThat(waiting.hasResult()).isFalse();
  }

  @Test
  void synchronousReportSharesReceiptAndIsIdempotent() {
    ledger.report(buy.getId(), trade, BigDecimal.TEN, 1);
    ledger.report(buy.getId(), trade, BigDecimal.TEN, 1);
    assertThat(orders.findById(buy.getId()).orElseThrow().getRemainingQuantity()).isEqualTo(2);
    assertThat(orders.findById(buy.getId()).orElseThrow().getStatus())
        .isEqualTo(OrderStatus.PARTIALLY_FILLED);
  }
}
