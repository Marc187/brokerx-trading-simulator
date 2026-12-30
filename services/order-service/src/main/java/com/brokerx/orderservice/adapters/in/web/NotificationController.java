package com.brokerx.orderservice.adapters.in.web;

import com.brokerx.orderservice.application.ExecutionLedger;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.async.DeferredResult;

@RestController
@RequiredArgsConstructor
public class NotificationController {
  private final JdbcTemplate db;

  public record Notification(
      long id,
      UUID orderId,
      UUID tradeId,
      String symbol,
      String side,
      long quantity,
      BigDecimal price,
      String status,
      String outcome,
      long remainingQuantity,
      Instant createdAt) {}

  private record Subscription(
      UUID account, long after, DeferredResult<List<Notification>> response) {}

  private final java.util.Set<Subscription> pending = ConcurrentHashMap.newKeySet();

  @GetMapping("/orders/me/notifications")
  public DeferredResult<List<Notification>> notifications(
      @AuthenticationPrincipal Jwt jwt,
      @RequestParam(defaultValue = "0") long after,
      @RequestParam(defaultValue = "0") int wait) {
    var account = UUID.fromString(jwt.getSubject());
    int seconds = Math.clamp(wait, 0, 15);
    var response = new DeferredResult<List<Notification>>(1000L * seconds, List.of());
    var subscription = new Subscription(account, after, response);
    if (seconds > 0) {
      response.onCompletion(() -> pending.remove(subscription));
      pending.add(subscription);
    }
    try {
      // Register before reading so a concurrent commit cannot miss the open request.
      deliver(subscription, seconds == 0);
      return response;
    } catch (RuntimeException ex) {
      pending.remove(subscription);
      throw ex;
    }
  }

  @TransactionalEventListener
  public void committed(ExecutionLedger.Updated update) {
    for (var subscription : pending)
      if (subscription.account().equals(update.accountId())) deliver(subscription, false);
  }

  private void deliver(Subscription subscription, boolean immediate) {
    boolean latest = subscription.after() == 0 && immediate;
    var items =
        db.query(
            """
        SELECT * FROM execution_notifications WHERE account_id=? AND id>?
        ORDER BY id
        """
                + (latest ? " DESC" : " ASC")
                + " LIMIT 20",
            (r, i) ->
                new Notification(
                    r.getLong("id"),
                    r.getObject("order_id", UUID.class),
                    r.getObject("trade_id", UUID.class),
                    r.getString("symbol"),
                    r.getString("side"),
                    r.getLong("quantity"),
                    r.getBigDecimal("price"),
                    r.getString("status"),
                    r.getString("outcome"),
                    r.getLong("remaining_quantity"),
                    r.getTimestamp("created_at").toInstant()),
            subscription.account(),
            subscription.after());
    if (immediate || !items.isEmpty())
      subscription.response().setResult(latest ? items.reversed() : items);
  }
}
