package com.brokerx.walletservice.application;

import ch.qos.logback.classic.Logger;
import com.brokerx.walletservice.ports.in.dto.ApplyFillCommand;
import com.brokerx.walletservice.domain.Position;
import com.brokerx.walletservice.domain.Wallet;
import com.brokerx.walletservice.ports.in.WalletService;
import com.brokerx.walletservice.ports.in.dto.DepositFundsCommand;
import com.brokerx.walletservice.ports.in.dto.WalletDTO;
import com.brokerx.walletservice.ports.out.PaymentGateway;
import com.brokerx.walletservice.ports.out.PositionRepository;
import com.brokerx.walletservice.ports.out.WalletRepository;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WalletServiceAdapter implements WalletService {
  private static final Logger log = (Logger) LoggerFactory.getLogger(WalletServiceAdapter.class);

  private static final BigDecimal MIN = new BigDecimal("10.00");
  private static final BigDecimal MAX = new BigDecimal("100000.00");

  private final WalletRepository walletRepository;
  private final PositionRepository positionRepository;
  private final PaymentGateway paymentGateway;

  public WalletServiceAdapter(
      WalletRepository walletRepository,
      PositionRepository positionRepository,
      PaymentGateway paymentGateway) {
    this.walletRepository = walletRepository;
    this.positionRepository = positionRepository;
    this.paymentGateway = paymentGateway;
  }

  @Override
  @Transactional
  public BigDecimal deposit(DepositFundsCommand cmd) {
    if (cmd.amount() == null || cmd.amount().compareTo(MIN) < 0 || cmd.amount().compareTo(MAX) > 0)
      throw new IllegalArgumentException("Amount out of allowed range [10, 100000]");

    boolean accepted = paymentGateway.authorizePayment(cmd.amount());
    if (!accepted) {
      log.info("audit.deposit.failed accountId={} amount={}", cmd.accountId(), cmd.amount());
      throw new IllegalStateException("Payment not accepted");
    }

    Wallet wallet = ensureWallet(cmd.accountId());

    wallet.deposit(cmd.amount());
    Wallet newWallet = walletRepository.save(wallet);

    return newWallet.getBalance();
  }

  @Override
  @Transactional
  public WalletDTO getWalletByAccountId(UUID accountId) {
    if (accountId == null) {
      throw new IllegalArgumentException("Account ID cannot be null");
    }

    Wallet wallet = ensureWallet(accountId);
    return WalletDTO.fromDomain(wallet);
  }

  @Override
  @Transactional
  public WalletDTO createWallet(UUID accountId) {
      Wallet wallet = ensureWallet(accountId);
      return WalletDTO.fromDomain(wallet);
  }

  @Transactional
  protected Wallet ensureWallet(UUID accountId) {
    if (accountId == null) {
      throw new IllegalArgumentException("Account ID cannot be null");
    }

    return walletRepository
        .findByAccountId(accountId)
        .orElseGet(
            () -> {
              Wallet newWallet = Wallet.create(accountId);

              try {
                return walletRepository.save(newWallet);
              } catch (DataIntegrityViolationException e) {
                log.warn(
                    "Race condition detected: wallet already created for accountId={}", accountId);
                // If two threads try to create the wallet simultaneously, one will fail
                // So just fetch the existing one again
                return walletRepository
                    .findByAccountId(accountId)
                    .orElseThrow(
                        () ->
                            new IllegalStateException(
                                "Failed to ensure wallet for account " + accountId));
              }
            });
  }

  @Override
  @Transactional
  public void applyFill(ApplyFillCommand applyFillCommand) {
    UUID buyerId = applyFillCommand.buyerAccountId();
    UUID sellerId = applyFillCommand.sellerAccountId();
    String symbol = applyFillCommand.symbol();
    long quantity = applyFillCommand.quantity();
    BigDecimal price = applyFillCommand.price();

    // Ajust wallet funds
    BigDecimal total = price.multiply(BigDecimal.valueOf(quantity));
    Wallet buyerWallet = ensureWallet(buyerId);
    Wallet sellerWallet = ensureWallet(sellerId);

    buyerWallet.withdraw(total);
    sellerWallet.deposit(total);
    walletRepository.save(buyerWallet);
    walletRepository.save(sellerWallet);

    // Ajust positions
    Instant now = Instant.now();
    Position sellerPosition =
        positionRepository
            .findPositionByAccountIdAndSymbol(sellerId, symbol)
            .orElseThrow(
                () -> new IllegalStateException("Seller has no position for symbol " + symbol));

    Optional<Position> buyerPosOpt =
        positionRepository.findPositionByAccountIdAndSymbol(buyerId, symbol);
    Position buyerPosition =
        buyerPosOpt.orElseGet(
            () ->
                Position.builder()
                    .accountId(buyerId)
                    .symbol(symbol)
                    .quantity(BigInteger.ZERO)
                    .updatedAt(now)
                    .build());

    BigInteger buyerNewQuantity = buyerPosition.getQuantity().add(BigInteger.valueOf(quantity));
    buyerPosition.setQuantity(buyerNewQuantity);
    buyerPosition.setUpdatedAt(now);
    positionRepository.save(buyerPosition);

    BigInteger sellerNewQuantity =
        sellerPosition.getQuantity().subtract(BigInteger.valueOf(quantity));
    if (sellerNewQuantity.compareTo(BigInteger.ZERO) < 0) {
      throw new IllegalStateException("Seller has no position for symbol " + symbol);
    }

    sellerPosition.setQuantity(sellerNewQuantity);
    sellerPosition.setUpdatedAt(now);
    positionRepository.save(sellerPosition);
  }
}
