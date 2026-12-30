package com.brokerx.orderservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import com.brokerx.orderservice.application.ExecutionLedger;
import com.brokerx.orderservice.application.OrderServiceAdapter;
import com.brokerx.orderservice.domain.*;
import com.brokerx.orderservice.ports.in.PreTradeChecks;
import com.brokerx.orderservice.ports.in.dto.OrderCommand;
import com.brokerx.orderservice.ports.out.MatchingService;
import com.brokerx.orderservice.ports.out.OrderRepository;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
class ConcurrentPlacementTest {
  @Autowired OrderRepository orders;
  @Autowired ExecutionLedger ledger;
  @Autowired JdbcTemplate db;

  final UUID account = UUID.randomUUID();

  @AfterEach
  void cleanup() {
    db.update("DELETE FROM orders WHERE account_id=?", account);
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  void simultaneousReplaysShareOneOrderAndOnlyTheWinnerCanDispatch(boolean accepted)
      throws Exception {
    var cmd =
        new OrderCommand(
            account,
            UUID.randomUUID(),
            "AAPL",
            Side.BUY,
            OrderType.LIMIT,
            TIF.DAY,
            1,
            BigDecimal.TEN);
    var matching = mock(MatchingService.class);
    var bothChecked = new CyclicBarrier(2);
    PreTradeChecks checks =
        command -> {
          // Neither request can insert until both missed the initial lookup.
          try {
            bothChecked.await(10, TimeUnit.SECONDS);
          } catch (Exception e) {
            throw new AssertionError(e);
          }
          if (!accepted) throw new PreTradeChecks.PreTradeException("Insufficient balance");
        };
    var service = new OrderServiceAdapter(orders, checks, matching, ledger);
    try (var pool = Executors.newFixedThreadPool(2)) {
      var first = pool.submit(() -> service.placeOrder(cmd));
      var second = pool.submit(() -> service.placeOrder(cmd));
      var a = first.get(15, TimeUnit.SECONDS);
      var b = second.get(15, TimeUnit.SECONDS);
      assertThat(a.orderId()).isEqualTo(b.orderId());
      assertThat(a.status()).isEqualTo(accepted ? OrderStatus.WORKING : OrderStatus.REJECTED);
      assertThat(b.status()).isEqualTo(a.status());
      assertThat(orders.findByAccountId(account))
          .extracting(Order::getId)
          .containsExactly(a.orderId());
      verify(matching, times(accepted ? 1 : 0)).enqueueForMatching(any());
    }
  }
}
