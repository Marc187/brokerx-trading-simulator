package com.brokerx.orderservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.brokerx.orderservice.adapters.out.PreTradeChecksAdapter;
import com.brokerx.orderservice.application.OrderServiceAdapter;
import com.brokerx.orderservice.domain.Order;
import com.brokerx.orderservice.domain.OrderStatus;
import com.brokerx.orderservice.domain.OrderType;
import com.brokerx.orderservice.domain.Side;
import com.brokerx.orderservice.domain.TIF;
import com.brokerx.orderservice.ports.in.OrderService.Cancellation;
import com.brokerx.orderservice.ports.in.dto.InstrumentDTO;
import com.brokerx.orderservice.ports.in.dto.OrderCommand;
import com.brokerx.orderservice.ports.in.dto.PositionDTO;
import com.brokerx.orderservice.ports.out.MatchingService;
import com.brokerx.orderservice.ports.out.OrderRepository;
import com.brokerx.orderservice.ports.out.WalletService;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class OrderPlacementTest {
  private final WalletService wallet = mock(WalletService.class);
  private final MatchingService matching = mock(MatchingService.class);
  private final OrderRepository orders = mock(OrderRepository.class);
  private final OrderServiceAdapter service =
      new OrderServiceAdapter(
          orders,
          new PreTradeChecksAdapter(wallet),
          matching,
          mock(com.brokerx.orderservice.application.ExecutionLedger.class));
  private final UUID account = UUID.randomUUID();
  private final UUID clientId = UUID.randomUUID();

  private OrderCommand limit(Side side, String price) {
    when(wallet.getInstrumentBySymbol("AAPL"))
        .thenReturn(
            new InstrumentDTO(
                "AAPL",
                "Apple",
                new BigDecimal("100"),
                new BigDecimal("0.01"),
                BigDecimal.TEN,
                true,
                Instant.EPOCH));
    when(orders.insertIfAbsent(any(Order.class))).thenReturn(true);
    return new OrderCommand(
        account, clientId, "AAPL", side, OrderType.LIMIT, TIF.DAY, 2, new BigDecimal(price));
  }

  @Test
  void replayReturnsExistingOrderWithoutResubmitting() {
    var cmd = limit(Side.BUY, "100");
    var prior =
        Order.create(
            clientId, account, "AAPL", Side.BUY, OrderType.LIMIT, TIF.DAY, 2, cmd.limitPrice());
    prior.setStatus(OrderStatus.FILLED);
    when(orders.findByAccountIdAndClientOrderId(account, clientId)).thenReturn(Optional.of(prior));
    var result = service.placeOrder(cmd);
    assertEquals(prior.getId(), result.orderId());
    assertEquals(OrderStatus.FILLED, result.status());
    verify(orders, never()).insertIfAbsent(any());
    verifyNoInteractions(wallet, matching);
  }

  @Test
  void exactBuyingPowerAcceptsAtUpperBandAndPersistsBeforeMatching() {
    when(wallet.getBalance(account)).thenReturn(new BigDecimal("220.00"));
    var response = service.placeOrder(limit(Side.BUY, "110.00"));
    assertEquals(OrderStatus.WORKING, response.status());
    var sequence = inOrder(orders, matching);
    sequence.verify(orders).insertIfAbsent(argThat(o -> response.orderId().equals(o.getId())));
    sequence
        .verify(matching)
        .enqueueForMatching(argThat(o -> response.orderId().equals(o.getId())));
  }

  @Test
  void rejectsInsufficientFundsUsingLimitPriceInsteadOfQuote() {
    when(wallet.getBalance(account)).thenReturn(new BigDecimal("219.99"));
    reject(limit(Side.BUY, "110.00"));
  }

  @Test
  void refusesToSellMoreSharesThanOwned() {
    when(wallet.getPosition(account, "AAPL"))
        .thenReturn(
            new PositionDTO(UUID.randomUUID(), account, "AAPL", BigInteger.ONE, Instant.EPOCH));
    reject(limit(Side.SELL, "100"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"100.001", "89.99", "110.01"})
  void rejectsOffTickAndOutOfBandOrders(String price) {
    when(wallet.getBalance(account)).thenReturn(new BigDecimal("1000"));
    reject(limit(Side.BUY, price));
    verify(wallet, never()).getBalance(any());
  }

  @Test
  void doesNotTradeInactiveInstruments() {
    var cmd = limit(Side.BUY, "100");
    when(wallet.getInstrumentBySymbol("AAPL"))
        .thenReturn(
            new InstrumentDTO(
                "AAPL",
                "Apple",
                new BigDecimal("100"),
                new BigDecimal("0.01"),
                BigDecimal.TEN,
                false,
                Instant.EPOCH));
    reject(cmd);
    verify(wallet, never()).getBalance(any());
  }

  @Test
  void timeoutDoesNotOverwriteAnOrderThatMayAlreadyHaveFilled() {
    var cmd = limit(Side.BUY, "100");
    when(wallet.getBalance(account)).thenReturn(new BigDecimal("220"));
    doThrow(new IllegalStateException("upstream details")).when(matching).enqueueForMatching(any());
    var error =
        assertThrows(
            OrderServiceAdapter.MatchingOutcomeUnknown.class, () -> service.placeOrder(cmd));
    assertFalse(error.getMessage().contains("upstream details"));
    verify(orders, times(1)).insertIfAbsent(any());
    verify(orders)
        .insertIfAbsent(
            argThat(o -> o.getId().equals(error.orderId) && o.getStatus() == OrderStatus.WORKING));
  }

  @Test
  void databaseFailureDoesNotTriggerAnotherWrite() {
    var cmd = limit(Side.BUY, "100");
    when(wallet.getBalance(account)).thenReturn(new BigDecimal("220"));
    when(orders.insertIfAbsent(any())).thenThrow(new IllegalStateException("database unavailable"));
    assertThrows(IllegalStateException.class, () -> service.placeOrder(cmd));
    verify(orders, times(1)).insertIfAbsent(any());
    verifyNoInteractions(matching);
  }

  private void reject(OrderCommand cmd) {
    var response = service.placeOrder(cmd);
    assertEquals(OrderStatus.REJECTED, response.status());
    verify(orders).insertIfAbsent(argThat(o -> o.getStatus() == OrderStatus.REJECTED));
    verifyNoInteractions(matching);
  }

  private Order stored(OrderStatus status) {
    Order order =
        Order.create(
            clientId,
            account,
            "AAPL",
            Side.BUY,
            OrderType.LIMIT,
            TIF.DAY,
            2,
            new BigDecimal("100"));
    order.setStatus(status);
    when(orders.findById(order.getId())).thenReturn(Optional.of(order));
    return order;
  }

  @Test
  void otherAccountCannotCancelOrIdentifyOrder() {
    Order order = stored(OrderStatus.WORKING);
    assertEquals(Cancellation.NOT_FOUND, service.cancel(order.getId(), UUID.randomUUID()));
    assertEquals(Cancellation.NOT_FOUND, service.cancel(UUID.randomUUID(), account));
    verifyNoInteractions(matching);
  }

  @Test
  void repeatCancelIsSuccessfulWithoutResubmission() {
    Order order = stored(OrderStatus.CANCELED);
    assertEquals(Cancellation.CANCELED, service.cancel(order.getId(), account));
    verifyNoInteractions(matching);
  }

  @Test
  void matchingMustConfirmBeforeOrdersUpdates() {
    Order order = stored(OrderStatus.PARTIALLY_FILLED);
    UUID id = order.getId();
    when(matching.cancel(id)).thenReturn(true);
    when(orders.cancelRemaining(id, account)).thenReturn(true);
    assertEquals(Cancellation.CANCELED, service.cancel(id, account));
    var sequence = inOrder(matching, orders);
    sequence.verify(matching).cancel(id);
    sequence.verify(orders).cancelRemaining(id, account);
  }

  @Test
  void losingRaceWithFillDoesNotOverwriteExecution() {
    UUID id = stored(OrderStatus.WORKING).getId();
    when(matching.cancel(id)).thenReturn(false);
    assertEquals(Cancellation.CONFLICT, service.cancel(id, account));
    verify(orders, never()).cancelRemaining(any(), any());
  }

  @Test
  void timeoutLeavesCancellationRetryable() {
    UUID id = stored(OrderStatus.WORKING).getId();
    when(matching.cancel(id)).thenThrow(new IllegalStateException("timeout"));
    assertThrows(
        OrderServiceAdapter.MatchingOutcomeUnknown.class, () -> service.cancel(id, account));
    verify(orders, never()).cancelRemaining(any(), any());
  }
}
