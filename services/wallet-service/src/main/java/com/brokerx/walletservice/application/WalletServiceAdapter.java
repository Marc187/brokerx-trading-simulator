package com.brokerx.walletservice.application;

import ch.qos.logback.classic.Logger;
import com.brokerx.walletservice.domain.Position;
import com.brokerx.walletservice.domain.SettlementRejected;
import com.brokerx.walletservice.domain.Wallet;
import com.brokerx.walletservice.ports.in.WalletService;
import com.brokerx.walletservice.ports.in.dto.ApplyFillCommand;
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
    if (cmd.accountId() == null) throw new IllegalArgumentException("Account ID cannot be null");
    if (cmd.amount() == null || cmd.amount().compareTo(MIN) < 0 || cmd.amount().compareTo(MAX) > 0)
      throw new IllegalArgumentException("Amount out of allowed range [10, 100000]");

    boolean accepted = paymentGateway.authorizePayment(cmd.amount());
    if (!accepted) {
      log.info("audit.deposit.failed accountId={} amount={}", cmd.accountId(), cmd.amount());
      throw new IllegalStateException("Payment not accepted");
    }

    Wallet wallet = walletRepository.lockOrCreate(cmd.accountId());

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

  private Wallet ensureWallet(UUID accountId) {
    if (accountId == null) {
      throw new IllegalArgumentException("Account ID cannot be null");
    }
    return walletRepository
        .findByAccountId(accountId)
        .orElseGet(() -> walletRepository.lockOrCreate(accountId));
  }

  @Override
  @Transactional
  public void applyFill(ApplyFillCommand applyFillCommand) {
    UUID buyerId = applyFillCommand.buyerAccountId();
    UUID sellerId = applyFillCommand.sellerAccountId();
    String symbol = applyFillCommand.symbol();
    long quantity = applyFillCommand.quantity();
    BigDecimal price = applyFillCommand.price();

    if (buyerId.equals(sellerId)) {
      throw new SettlementRejected("Buyer and seller must be different accounts");
    }
    if (quantity <= 0 || price == null || price.signum() <= 0)
      throw new SettlementRejected("Invalid fill amount");
    BigDecimal total = price.multiply(BigDecimal.valueOf(quantity));
    // Opposite trades must lock the same two wallets in the same order.
    boolean buyerFirst = buyerId.compareTo(sellerId) < 0;
    Wallet first = walletRepository.lockOrCreate(buyerFirst ? buyerId : sellerId);
    Wallet second = walletRepository.lockOrCreate(buyerFirst ? sellerId : buyerId);
    Wallet buyerWallet = buyerFirst ? first : second;
    Wallet sellerWallet = buyerFirst ? second : first;

    if (buyerWallet.getBalance().compareTo(total) < 0)
      throw new SettlementRejected("Insufficient buyer funds");
    buyerWallet.withdraw(total);
    sellerWallet.deposit(total);
    walletRepository.save(buyerWallet);
    walletRepository.save(sellerWallet);

    // Adjust positions
    Instant now = Instant.now();
    Position sellerPosition =
        positionRepository
            .findPositionByAccountIdAndSymbol(sellerId, symbol)
            .orElseThrow(
                () -> new SettlementRejected("Seller has no position for symbol " + symbol));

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
      throw new SettlementRejected("Seller has no position for symbol " + symbol);
    }

    sellerPosition.setQuantity(sellerNewQuantity);
    sellerPosition.setUpdatedAt(now);
    positionRepository.save(sellerPosition);
  }
}
