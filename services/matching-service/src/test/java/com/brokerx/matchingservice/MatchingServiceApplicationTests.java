package com.brokerx.matchingservice;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.brokerx.matchingservice.adapters.out.persistence.orderworking.OrderWorkingEntity;
import com.brokerx.matchingservice.adapters.out.persistence.orderworking.OrderWorkingJpaRepository;
import com.brokerx.matchingservice.domain.OrderStatus;
import com.brokerx.matchingservice.domain.OrderType;
import com.brokerx.matchingservice.domain.Side;
import com.brokerx.matchingservice.domain.TIF;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class MatchingServiceApplicationTests {
  @Autowired OrderWorkingJpaRepository book;

  @ParameterizedTest
  @EnumSource(Side.class)
  void partiallyFilledOrderKeepsTimePriorityForMarketAndLimitOrders(Side side) {
    String symbol = "TEST";
    BigDecimal price = new BigDecimal("100.00");
    UUID earlier = UUID.randomUUID();
    book.save(
        new OrderWorkingEntity(
            earlier,
            UUID.randomUUID(),
            UUID.randomUUID(),
            symbol,
            side,
            OrderType.LIMIT,
            TIF.DAY,
            10,
            3,
            price,
            OrderStatus.PARTIALLY_FILLED,
            Instant.EPOCH));
    book.saveAndFlush(
        new OrderWorkingEntity(
            UUID.randomUUID(),
            UUID.randomUUID(),
            UUID.randomUUID(),
            symbol,
            side,
            OrderType.LIMIT,
            TIF.DAY,
            10,
            10,
            price,
            OrderStatus.WORKING,
            Instant.EPOCH.plusSeconds(1)));

    var market = side == Side.SELL ? book.lockBestAskAny(symbol) : book.lockBestBidAny(symbol);
    var limit =
        side == Side.SELL
            ? book.lockBestAskUpToPrice(symbol, price)
            : book.lockBestBidDownToPrice(symbol, price);

    assertEquals(earlier, market.orElseThrow().getOrderId());
    assertEquals(earlier, limit.orElseThrow().getOrderId());
  }
}
