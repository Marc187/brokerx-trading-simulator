package com.brokerx.matchingservice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.brokerx.matchingservice.application.MatchingServiceAdapter;
import com.brokerx.matchingservice.domain.OrderStatus;
import com.brokerx.matchingservice.domain.OrderType;
import com.brokerx.matchingservice.domain.OrderWorking;
import com.brokerx.matchingservice.domain.Side;
import com.brokerx.matchingservice.domain.TIF;
import com.brokerx.matchingservice.domain.Trade;
import com.brokerx.matchingservice.domain.TradeEvent;
import com.brokerx.matchingservice.ports.in.dto.OrderDTO;
import com.brokerx.matchingservice.ports.out.OrderService;
import com.brokerx.matchingservice.ports.out.OrderWorkingRepository;
import com.brokerx.matchingservice.ports.out.TradeOutbox;
import com.brokerx.matchingservice.ports.out.TradeRepository;
import com.brokerx.matchingservice.ports.out.WalletService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MatchingServiceAdapterTest {
  @Mock OrderWorkingRepository book;
  @Mock TradeRepository trades;
  @Mock OrderService orders;
  @Mock WalletService wallet;
  MatchingServiceAdapter engine;
  @Mock TradeOutbox outbox;

  @BeforeEach
  void setup() {
    engine = new MatchingServiceAdapter(book, trades, orders, wallet, Optional.empty());
  }

  @Test
  void asyncSellWritesMatchedTradeInsteadOfCallingWalletAndSendingReports() {
    engine = new MatchingServiceAdapter(book, trades, orders, wallet, Optional.of(outbox));
    OrderDTO sell = incoming(Side.SELL, OrderType.MARKET, TIF.IOC);
    OrderWorking bid = resting(Side.BUY, 2);
    when(book.lockBestBidAny("AAPL")).thenReturn(Optional.of(bid)).thenReturn(Optional.empty());
    engine.accept(sell);
    var saved = ArgumentCaptor.forClass(Trade.class);
    verify(trades).save(saved.capture());
    Trade trade = saved.getValue();
    verify(outbox)
        .append(
            new TradeEvent(
                trade.getId(),
                bid.getOrderId(),
                sell.id(),
                bid.getAccountId(),
                sell.accountId(),
                "AAPL",
                bid.getLimitPrice(),
                2,
                0,
                3,
                trade.getTradedAt()));
    verify(orders).updateOrderStatus(sell.id(), OrderStatus.WORKING);
    verify(orders).updateOrderStatus(sell.id(), OrderStatus.CANCELED);
    verifyNoMoreInteractions(orders);
    verifyNoInteractions(wallet);
  }

  @Test
  void buyExecutesAtRestingPriceAndReportsBothSides() {
    OrderDTO buy = incoming(Side.BUY, OrderType.LIMIT, TIF.DAY);
    OrderWorking ask = resting(Side.SELL, 8);
    when(book.lockBestAskUpToPrice("AAPL", buy.limitPrice())).thenReturn(Optional.of(ask));

    engine.accept(buy);

    var saved = ArgumentCaptor.forClass(Trade.class);
    verify(trades).save(saved.capture());
    Trade trade = saved.getValue();
    assertEquals(buy.id(), trade.getBuyOrderId());
    assertEquals(ask.getOrderId(), trade.getSellOrderId());
    assertEquals(ask.getLimitPrice(), trade.getPrice());
    assertEquals(5L, trade.getQuantity());
    verify(wallet).applyFill(trade, buy.accountId(), ask.getAccountId());
    verify(orders)
        .sendExecutionReport(
            buy.id(), trade.getId(), ask.getLimitPrice(), 5, 0, OrderStatus.FILLED);
    verify(orders)
        .sendExecutionReport(
            ask.getOrderId(),
            trade.getId(),
            ask.getLimitPrice(),
            5,
            3,
            OrderStatus.PARTIALLY_FILLED);
    assertEquals(3, ask.getRemainingQuantity());
    verify(book).save(ask);
  }

  @Test
  void marketSellCancelsOnlyTheUnfilledRemainder() {
    OrderDTO sell = incoming(Side.SELL, OrderType.MARKET, TIF.IOC);
    OrderWorking bid = resting(Side.BUY, 2);
    when(book.lockBestBidAny("AAPL")).thenReturn(Optional.of(bid)).thenReturn(Optional.empty());

    engine.accept(sell);

    var saved = ArgumentCaptor.forClass(Trade.class);
    verify(trades).save(saved.capture());
    Trade trade = saved.getValue();
    assertEquals(2L, trade.getQuantity());
    assertEquals(OrderStatus.FILLED, bid.getStatus());
    verify(wallet).applyFill(trade, bid.getAccountId(), sell.accountId());
    verify(orders)
        .sendExecutionReport(
            sell.id(), trade.getId(), bid.getLimitPrice(), 2, 3, OrderStatus.PARTIALLY_FILLED);
    verify(orders).updateOrderStatus(sell.id(), OrderStatus.CANCELED);
  }

  @Test
  void fillOrKillDoesNotSettleAnIncompleteTrade() {
    OrderDTO buy = incoming(Side.BUY, OrderType.MARKET, TIF.FOK);
    when(book.lockBestAskAny("AAPL")).thenReturn(Optional.of(resting(Side.SELL, 4)));

    assertThrows(MatchingServiceAdapter.FokNotFilledException.class, () -> engine.accept(buy));

    verify(orders).updateOrderStatus(buy.id(), OrderStatus.CANCELED);
    verifyNoInteractions(trades, wallet);
  }

  @Test
  void rejectsDayMarketOrdersBeforeEnteringTheBook() {
    OrderDTO buy = incoming(Side.BUY, OrderType.MARKET, TIF.DAY);

    assertThrows(IllegalArgumentException.class, () -> engine.accept(buy));

    verify(orders).updateOrderStatus(buy.id(), OrderStatus.REJECTED);
    verifyNoInteractions(book, trades, wallet);
  }

  private OrderDTO incoming(Side side, OrderType type, TIF tif) {
    return new OrderDTO(
        UUID.randomUUID(),
        UUID.randomUUID(),
        UUID.randomUUID(),
        "AAPL",
        side,
        type,
        tif,
        5,
        5,
        type == OrderType.LIMIT ? new BigDecimal("101.00") : null,
        OrderStatus.WORKING,
        Instant.EPOCH.plusSeconds(1));
  }

  private OrderWorking resting(Side side, long quantity) {
    return new OrderWorking(
        UUID.randomUUID(),
        UUID.randomUUID(),
        UUID.randomUUID(),
        "AAPL",
        side,
        OrderType.LIMIT,
        TIF.DAY,
        quantity,
        quantity,
        new BigDecimal("100.00"),
        OrderStatus.WORKING,
        Instant.EPOCH);
  }
}
