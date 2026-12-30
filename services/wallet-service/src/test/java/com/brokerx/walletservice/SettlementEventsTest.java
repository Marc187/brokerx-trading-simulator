package com.brokerx.walletservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.brokerx.walletservice.events.SettlementConsumer;
import com.brokerx.walletservice.events.SettlementPublisher;
import com.brokerx.walletservice.ports.in.WalletService;
import com.brokerx.walletservice.ports.in.dto.DepositFundsCommand;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
class SettlementEventsTest {
  @Autowired JdbcTemplate db;
  @Autowired WalletService wallets;
  @Autowired TransactionTemplate transactions;
  @Autowired ObjectMapper mapper;

  private final UUID trade = UUID.randomUUID();
  private final UUID buyer = UUID.randomUUID();
  private final UUID seller = UUID.randomUUID();
  private final String payload =
      """
      {"tradeId":"%s","buyOrderId":"%s","sellOrderId":"%s","buyerAccountId":"%s",
      "sellerAccountId":"%s","symbol":"AAPL","price":20.00,"quantity":2,
      "buyRemaining":0,"sellRemaining":0,"tradedAt":"2025-12-01T00:00:00Z"}
      """
          .formatted(trade, UUID.randomUUID(), UUID.randomUUID(), buyer, seller);

  @AfterEach
  void cleanUp() {
    db.update("DELETE FROM settlement_outbox WHERE trade_id=?", trade);
    db.update("DELETE FROM positions WHERE account_id IN (?,?)", buyer, seller);
    db.update("DELETE FROM wallets WHERE account_id IN (?,?)", buyer, seller);
  }

  @Test
  void duplicateDeliveryAndBrokerRetryOnlyTransferOnce() throws Exception {
    wallets.deposit(new DepositFundsCommand(buyer, new BigDecimal("100")));
    seedShares();
    var consumer = new SettlementConsumer(db, transactions, wallets, mapper);
    consumer.settle(payload);
    consumer.settle(payload);
    assertEquals(60, wallets.getWalletByAccountId(buyer).balance().intValueExact());
    assertEquals(40, wallets.getWalletByAccountId(seller).balance().intValueExact());
    assertEquals(2, shares(buyer));
    assertEquals(1, shares(seller));

    KafkaTemplate<String, String> kafka = mock(KafkaTemplate.class);
    var publisher = new SettlementPublisher(db, kafka);
    when(kafka.send("brokerx.settled.v1", trade.toString(), payload))
        .thenReturn(CompletableFuture.failedFuture(new RuntimeException("offline")))
        .thenReturn(CompletableFuture.completedFuture(null));
    assertThrows(ExecutionException.class, publisher::publish);
    assertFalse(published());
    publisher.publish();
    assertTrue(published());
    publisher.publish();
    verify(kafka, times(2)).send("brokerx.settled.v1", trade.toString(), payload);
  }

  @Test
  void missingSharesRollsBackCashAndPublishesOnlyRefusalEvenAfterRetry() throws Exception {
    wallets.deposit(new DepositFundsCommand(buyer, new BigDecimal("100")));
    var consumer = new SettlementConsumer(db, transactions, wallets, mapper);
    consumer.settle(payload);
    seedShares();
    consumer.settle(payload);
    assertEquals(100, wallets.getWalletByAccountId(buyer).balance().intValueExact());
    assertEquals(0, wallets.getWalletByAccountId(seller).balance().intValueExact());
    assertEquals(3, shares(seller));
    assertNotNull(
        db.queryForObject(
            "SELECT rejection_reason FROM settlement_outbox WHERE trade_id=?",
            String.class,
            trade));
    KafkaTemplate<String, String> kafka = mock(KafkaTemplate.class);
    var publisher = new SettlementPublisher(db, kafka);
    when(kafka.send("brokerx.rejected.v1", trade.toString(), payload))
        .thenReturn(CompletableFuture.failedFuture(new RuntimeException("offline")))
        .thenReturn(CompletableFuture.completedFuture(null));
    assertThrows(ExecutionException.class, publisher::publish);
    assertFalse(published());
    publisher.publish();
    assertTrue(published());
    consumer.settle(payload);
    publisher.publish();
    verify(kafka, times(2)).send("brokerx.rejected.v1", trade.toString(), payload);
    verifyNoMoreInteractions(kafka);
    assertEquals(100, wallets.getWalletByAccountId(buyer).balance().intValueExact());
    assertEquals(3, shares(seller));
  }

  private boolean published() {
    return db.queryForObject(
        "SELECT published_at IS NOT NULL FROM settlement_outbox WHERE trade_id=?",
        Boolean.class,
        trade);
  }

  private void seedShares() {
    db.update(
        "INSERT INTO positions(id,account_id,symbol,quantity) VALUES(?,?,'AAPL',3)",
        UUID.randomUUID(),
        seller);
  }

  private int shares(UUID account) {
    return db.queryForObject(
        "SELECT quantity FROM positions WHERE account_id=? AND symbol='AAPL'",
        Integer.class,
        account);
  }
}
