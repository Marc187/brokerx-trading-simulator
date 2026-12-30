package com.brokerx.walletservice.events;

import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "brokerx.events.enabled", havingValue = "true")
public class SettlementPublisher {
  private final JdbcTemplate db;
  private final KafkaTemplate<String, String> kafka;

  public SettlementPublisher(JdbcTemplate db, KafkaTemplate<String, String> kafka) {
    this.db = db;
    this.kafka = kafka;
  }

  private record Entry(UUID tradeId, String payload, boolean rejected) {}

  @Scheduled(fixedDelayString = "${brokerx.events.poll-ms:100}")
  @Transactional(rollbackFor = Exception.class)
  public void publish() throws Exception {
    var entries =
        db.query(
            """
      SELECT trade_id,payload,rejection_reason IS NOT NULL AS rejected FROM settlement_outbox
      WHERE published_at IS NULL
      ORDER BY sequence_id LIMIT 50 FOR UPDATE
      """,
            (row, index) ->
                new Entry(row.getObject(1, UUID.class), row.getString(2), row.getBoolean(3)));
    for (var entry : entries) {
      // A crash after broker acknowledgement can replay this trade. Consumers deduplicate by trade
      // ID.
      kafka
          .send(
              entry.rejected() ? "brokerx.rejected.v1" : "brokerx.settled.v1",
              entry.tradeId().toString(),
              entry.payload())
          .get(10, TimeUnit.SECONDS);
      db.update(
          "UPDATE settlement_outbox SET published_at=NOW() WHERE trade_id=?", entry.tradeId());
    }
  }
}
