package com.brokerx.orderservice.adapters.in;

import com.brokerx.orderservice.application.ExecutionLedger;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.stereotype.Component;
import org.springframework.util.backoff.FixedBackOff;

@Component
@ConditionalOnProperty(name = "brokerx.events.enabled", havingValue = "true")
@RequiredArgsConstructor
public class SettlementConsumer {
  private final ObjectMapper mapper;
  private final ExecutionLedger ledger;

  record TradeEvent(
      UUID tradeId,
      UUID buyOrderId,
      UUID sellOrderId,
      UUID buyerAccountId,
      UUID sellerAccountId,
      String symbol,
      BigDecimal price,
      long quantity,
      long buyRemaining,
      long sellRemaining,
      Instant tradedAt) {}

  @KafkaListener(topics = "brokerx.settled.v1", groupId = "brokerx-orders-v1")
  public void receive(String json) throws Exception {
    resolve(json, ExecutionLedger.Outcome.SETTLED);
  }

  @KafkaListener(topics = "brokerx.rejected.v1", groupId = "brokerx-orders-rejected-v1")
  public void reject(String json) throws Exception {
    resolve(json, ExecutionLedger.Outcome.REJECTED);
  }

  private void resolve(String json, ExecutionLedger.Outcome outcome) throws Exception {
    var t = mapper.readValue(json, TradeEvent.class);
    ledger.resolve(
        outcome,
        t.tradeId(),
        t.buyOrderId(),
        t.sellOrderId(),
        t.buyerAccountId(),
        t.sellerAccountId(),
        t.symbol(),
        t.price(),
        t.quantity());
  }

  @Bean
  static DefaultErrorHandler settlementErrors() {
    // A malformed event requires operator intervention. Never acknowledge failed settlement.
    var handler = new DefaultErrorHandler(new FixedBackOff(2000, FixedBackOff.UNLIMITED_ATTEMPTS));
    handler.setClassifications(java.util.Map.of(Exception.class, true), true);
    return handler;
  }
}
