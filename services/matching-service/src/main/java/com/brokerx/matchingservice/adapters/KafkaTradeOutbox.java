package com.brokerx.matchingservice.adapters;

import com.brokerx.matchingservice.domain.TradeEvent;
import com.brokerx.matchingservice.ports.out.TradeOutbox;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@EnableScheduling
@ConditionalOnProperty(name = "brokerx.events.enabled", havingValue = "true")
public class KafkaTradeOutbox implements TradeOutbox {
  private final JdbcTemplate db;
  private final ObjectMapper json;
  private final KafkaTemplate<String, String> kafka;

  public KafkaTradeOutbox(
      JdbcTemplate db,
      ObjectMapper json,
      KafkaTemplate<String, String> kafka,
      MeterRegistry metrics) {
    this.db = db;
    this.json = json;
    this.kafka = kafka;
    metrics.gauge(
        "brokerx.outbox.pending",
        db,
        jdbc ->
            jdbc.queryForObject(
                "SELECT count(*) FROM trade_outbox WHERE published_at IS NULL", Long.class));
  }

  @Override
  @Transactional(propagation = Propagation.MANDATORY)
  public void append(TradeEvent event) {
    try {
      db.update(
          "INSERT INTO trade_outbox(trade_id,payload) VALUES (?,?)",
          event.tradeId(),
          json.writeValueAsString(event));
    } catch (JsonProcessingException e) {
      throw new IllegalStateException("Unable to serialize trade", e);
    }
  }

  private record Row(UUID tradeId, String payload) {}

  @Scheduled(fixedDelayString = "${brokerx.events.poll-ms:100}")
  @Transactional(rollbackFor = Exception.class)
  public void publish() throws Exception {
    // Serialize relays across replicas so a later fill cannot overtake an earlier one.
    if (!Boolean.TRUE.equals(
        db.queryForObject("SELECT pg_try_advisory_xact_lock(43007)", Boolean.class))) return;
    var batch =
        db.query(
            "SELECT trade_id,payload FROM trade_outbox WHERE published_at IS NULL ORDER BY seq LIMIT 50 FOR UPDATE",
            (rs, n) -> new Row(rs.getObject(1, UUID.class), rs.getString(2)));
    for (Row row : batch) {
      // A crash after acknowledgement can redeliver this trade. Consumers deduplicate by tradeId.
      kafka
          .send("brokerx.matched.v1", row.tradeId().toString(), row.payload())
          .get(10, TimeUnit.SECONDS);
      db.update("UPDATE trade_outbox SET published_at=now() WHERE trade_id=?", row.tradeId());
    }
  }
}
