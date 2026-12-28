package com.brokerx.walletservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.brokerx.walletservice.application.WalletServiceAdapter;
import com.brokerx.walletservice.domain.Position;
import com.brokerx.walletservice.domain.Wallet;
import com.brokerx.walletservice.ports.in.dto.ApplyFillCommand;
import com.brokerx.walletservice.ports.in.dto.DepositFundsCommand;
import com.brokerx.walletservice.ports.out.PaymentGateway;
import com.brokerx.walletservice.ports.out.PositionRepository;
import com.brokerx.walletservice.ports.out.WalletRepository;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class WalletSettlementTest {
  private final WalletRepository wallets = mock(WalletRepository.class);
  private final PositionRepository positions = mock(PositionRepository.class);
  private final PaymentGateway payments = mock(PaymentGateway.class);
  private final WalletServiceAdapter service =
      new WalletServiceAdapter(wallets, positions, payments);
  private final UUID buyer = UUID.randomUUID();
  private final UUID seller = UUID.randomUUID();

  @ParameterizedTest
  @ValueSource(strings = {"-1", "0", "9.99", "100000.01"})
  void rejectsOutOfRangeDepositsBeforeAuthorization(String value) {
    var cmd = new DepositFundsCommand(buyer, new BigDecimal(value));
    assertThrows(IllegalArgumentException.class, () -> service.deposit(cmd));
    verifyNoInteractions(payments, wallets);
  }

  @Test
  void declinedPaymentDoesNotModifyWallet() {
    var cmd = new DepositFundsCommand(buyer, BigDecimal.TEN);
    when(payments.authorizePayment(cmd.amount())).thenReturn(false);
    assertThrows(IllegalStateException.class, () -> service.deposit(cmd));
    verifyNoInteractions(wallets);
  }

  @ParameterizedTest
  @ValueSource(strings = {"10.00", "100000.00"})
  void includesBothDepositLimitsAndPreservesPreviousBalance(String value) {
    var amount = new BigDecimal(value);
    var wallet = fund(buyer, "0.75");
    when(payments.authorizePayment(amount)).thenReturn(true);
    when(wallets.save(wallet)).thenReturn(wallet);
    assertEquals(
        amount.add(new BigDecimal("0.75")),
        service.deposit(new DepositFundsCommand(buyer, amount)));
    verify(wallets).save(wallet);
  }

  @Test
  void settlementTransfersCashAndSharesAtExecutionPrice() {
    var buyerWallet = fund(buyer, "100.00");
    var sellerWallet = fund(seller, "5.00");
    var holdings =
        Position.builder().accountId(seller).symbol("AAPL").quantity(BigInteger.TEN).build();
    when(positions.findPositionByAccountIdAndSymbol(seller, "AAPL"))
        .thenReturn(Optional.of(holdings));
    service.applyFill(
        new ApplyFillCommand(
            UUID.randomUUID(), "AAPL", new BigDecimal("12.25"), 3, buyer, seller, Instant.now()));
    assertEquals(new BigDecimal("63.25"), buyerWallet.getBalance());
    assertEquals(new BigDecimal("41.75"), sellerWallet.getBalance());
    verify(wallets).save(buyerWallet);
    verify(wallets).save(sellerWallet);
    assertEquals(BigInteger.valueOf(7), holdings.getQuantity());
    verify(positions).save(holdings);
    verify(positions)
        .save(
            argThat(
                p ->
                    buyer.equals(p.getAccountId())
                        && "AAPL".equals(p.getSymbol())
                        && BigInteger.valueOf(3).equals(p.getQuantity())));
  }

  private Wallet fund(UUID account, String value) {
    var wallet = Wallet.create(account);
    wallet.deposit(new BigDecimal(value));
    when(wallets.findByAccountId(account)).thenReturn(Optional.of(wallet));
    return wallet;
  }
}
