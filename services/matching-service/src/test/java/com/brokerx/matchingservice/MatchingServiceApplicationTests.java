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

  @ParameterizedTest
  @EnumSource(
      value = OrderStatus.class,
      names = {"WORKING", "PARTIALLY_FILLED"})
  void cancellationRemovesOnlyOwnersUnfilledLiquidity(OrderStatus status) {
    UUID order = UUID.randomUUID(), account = UUID.randomUUID();
    long left = status == OrderStatus.WORKING ? 10 : 3;
    book.saveAndFlush(
        new OrderWorkingEntity(
            order,
            UUID.randomUUID(),
            account,
            "CANCEL",
            Side.SELL,
            OrderType.LIMIT,
            TIF.DAY,
            10,
            left,
            new BigDecimal("101.00"),
            status,
            Instant.now()));
    assertEquals(0, book.cancelRemaining(order, UUID.randomUUID()));
    assertEquals(order, book.lockBestAskAny("CANCEL").orElseThrow().getOrderId());
    assertEquals(1, book.cancelRemaining(order, account));
    assertEquals(1, book.cancelRemaining(order, account));
    var saved = book.findById(order).orElseThrow();
    assertEquals(OrderStatus.CANCELED, saved.getStatus());
    assertEquals(left, saved.getRemainingQuantity());
    assertEquals(true, book.lockBestAskAny("CANCEL").isEmpty());
  }

  @org.junit.jupiter.api.Test
  void alreadyFilledOrderCannotBeCanceled() {
    UUID order = UUID.randomUUID(), account = UUID.randomUUID();
    book.saveAndFlush(
        new OrderWorkingEntity(
            order,
            UUID.randomUUID(),
            account,
            "FILLED",
            Side.BUY,
            OrderType.LIMIT,
            TIF.DAY,
            10,
            0,
            new BigDecimal("101.00"),
            OrderStatus.FILLED,
            Instant.now()));
    assertEquals(0, book.cancelRemaining(order, account));
    assertEquals(OrderStatus.FILLED, book.findById(order).orElseThrow().getStatus());
  }
}
