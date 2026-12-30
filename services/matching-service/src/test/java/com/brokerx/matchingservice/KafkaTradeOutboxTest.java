package com.brokerx.matchingservice;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.brokerx.matchingservice.adapters.KafkaTradeOutbox;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.sql.ResultSet;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.kafka.core.KafkaTemplate;

@ExtendWith(MockitoExtension.class)
class KafkaTradeOutboxTest {
  @Mock JdbcTemplate db;
  @Mock KafkaTemplate<String, String> kafka;
  @Mock ResultSet row;

  @Test
  void relayRetriesTheSameTradeAfterFailedAcknowledgement() throws Exception {
    var outbox = new KafkaTradeOutbox(db, new ObjectMapper(), kafka, new SimpleMeterRegistry());
    UUID id = UUID.randomUUID();
    when(db.queryForObject(contains("pg_try_advisory_xact_lock"), eq(Boolean.class)))
        .thenReturn(true);
    when(row.getObject(1, UUID.class)).thenReturn(id);
    when(row.getString(2)).thenReturn("payload");
    when(db.query(contains("FROM trade_outbox"), any(RowMapper.class)))
        .thenAnswer(
            call -> {
              RowMapper<?> mapper = call.getArgument(1);
              return List.of(mapper.mapRow(row, 0));
            });
    when(kafka.send("brokerx.matched.v1", id.toString(), "payload"))
        .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("unavailable")))
        .thenReturn(CompletableFuture.completedFuture(null));

    assertThrows(ExecutionException.class, outbox::publish);
    verify(db, never()).update(anyString(), eq(id));
    outbox.publish();
    verify(kafka, times(2)).send("brokerx.matched.v1", id.toString(), "payload");
    verify(db).update(contains("SET published_at"), eq(id));
  }
}
