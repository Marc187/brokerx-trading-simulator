package com.brokerx.walletservice;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.brokerx.walletservice.ports.in.WalletService;
import com.brokerx.walletservice.ports.in.dto.DepositFundsCommand;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.UUID;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
class WalletServiceAdapterApplicationTests {
  @Autowired WalletService service;
  @Autowired JdbcTemplate jdbc;

  @ParameterizedTest
  @ValueSource(booleans = {false, true})
  void concurrentDepositsCreditEveryPaymentExactlyOnce(boolean existing) throws Exception {
    UUID account = UUID.randomUUID();
    int workers = 6;
    CyclicBarrier start = new CyclicBarrier(workers);
    try (var pool = Executors.newFixedThreadPool(workers)) {
      if (existing) service.deposit(new DepositFundsCommand(account, BigDecimal.TEN));
      var futures =
          IntStream.range(0, workers)
              .mapToObj(
                  i ->
                      pool.submit(
                          () -> {
                            start.await(10, TimeUnit.SECONDS);
                            return service.deposit(
                                new DepositFundsCommand(account, BigDecimal.TEN));
                          }))
              .toList();
      var balances = new HashSet<Integer>();
      for (Future<BigDecimal> f : futures)
        balances.add(f.get(20, TimeUnit.SECONDS).intValueExact());
      assertEquals(workers, balances.size());
      assertEquals(
          (workers + (existing ? 1 : 0)) * 10,
          service.getWalletByAccountId(account).balance().intValueExact());
    } finally {
      jdbc.update("DELETE FROM wallets WHERE account_id = ?", account);
    }
  }
}
