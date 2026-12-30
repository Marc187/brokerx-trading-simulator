package com.brokerx.walletservice.events;

import com.brokerx.walletservice.domain.SettlementRejected;
import com.brokerx.walletservice.ports.in.WalletService;
import com.brokerx.walletservice.ports.in.dto.ApplyFillCommand;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Component
@ConditionalOnProperty(name = "brokerx.events.enabled", havingValue = "true")
public class SettlementConsumer {
  private static final Logger log = LoggerFactory.getLogger(SettlementConsumer.class);
  private final JdbcTemplate db;
  private final TransactionTemplate transactions;
  private final WalletService wallets;
  private final ObjectMapper mapper;

  public SettlementConsumer(
      JdbcTemplate db,
      TransactionTemplate transactions,
      WalletService wallets,
      ObjectMapper mapper) {
    this.db = db;
    this.transactions = transactions;
    this.wallets = wallets;
    this.mapper = mapper;
  }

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
      Instant tradedAt) {
    ApplyFillCommand command() {
      return new ApplyFillCommand(
          tradeId, symbol, price, quantity, buyerAccountId, sellerAccountId, tradedAt);
    }
  }

  @KafkaListener(topics = "brokerx.matched.v1", groupId = "brokerx-wallet-v1")
  public void settle(String payload) throws JsonProcessingException {
    TradeEvent trade = mapper.readValue(payload, TradeEvent.class);
    try {
      transactions.executeWithoutResult(
          status -> {
            if (claim(trade.tradeId(), payload, null)) {
              wallets.applyFill(trade.command());
            }
          });
    } catch (SettlementRejected rejected) {
      // The wallet transaction has rolled back. Keep a durable record for reconciliation.
      transactions.executeWithoutResult(
          status -> claim(trade.tradeId(), payload, rejected.getMessage()));
      log.warn("Settlement rejected tradeId={} reason={}", trade.tradeId(), rejected.getMessage());
    }
  }

  private boolean claim(UUID tradeId, String payload, String rejection) {
    return db.update(
            """
      INSERT INTO settlement_outbox(trade_id, payload, rejection_reason)
      VALUES (?, ?, ?) ON CONFLICT (trade_id) DO NOTHING
      """,
            tradeId,
            payload,
            rejection)
        == 1;
  }
}
