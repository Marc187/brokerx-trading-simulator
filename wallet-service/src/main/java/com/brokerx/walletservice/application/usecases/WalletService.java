package com.brokerx.walletservice.application.usecases;

import ch.qos.logback.classic.Logger;
import com.brokerx.walletservice.domain.Wallet;
import com.brokerx.walletservice.ports.in.WalletUseCase;
import com.brokerx.walletservice.ports.in.dto.DepositFundsCommand;
import com.brokerx.walletservice.ports.out.PaymentGateway;
import com.brokerx.walletservice.ports.out.WalletRepository;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class WalletService implements WalletUseCase {
    private static final Logger log = (Logger) LoggerFactory.getLogger(WalletService.class);

    private static final BigDecimal MIN = new BigDecimal("10.00");
    private static final BigDecimal MAX = new BigDecimal("100000.00");

    private final WalletRepository walletRepository;
    private final PaymentGateway paymentGateway;

    public WalletService(WalletRepository walletRepository, PaymentGateway paymentGateway) {
        this.walletRepository = walletRepository;
        this.paymentGateway = paymentGateway;
    }

    @Override
    @Transactional
    public BigDecimal deposit(DepositFundsCommand cmd) {
        if (cmd.amount() == null || cmd.amount().compareTo(MIN) < 0 || cmd.amount().compareTo(MAX) > 0)
            throw new IllegalArgumentException("Amount out of allowed range [10, 100000]");

        boolean accepted = paymentGateway.authorizePayment(cmd.amount());
        if (!accepted) {
            log.info("audit.deposit.failed accountId={} amount={}",
                    cmd.accountId(), cmd.amount());
            throw new IllegalStateException("Payment not accepted");
        }

        Wallet wallet = ensureWallet(cmd.accountId());

        Wallet newWallet = wallet.deposit(cmd.amount());
        walletRepository.save(newWallet);

        return newWallet.getBalance();
    }

    @Override
    @Transactional
    public Wallet getWalletByAccountId(UUID accountId) {
        if (accountId == null) {
            throw new IllegalArgumentException("Account ID cannot be null");
        }

        return ensureWallet(accountId);
    }

    @Override
    @Transactional
    public Wallet createWallet(UUID accountId) {
        return ensureWallet(accountId);
    }

    @Transactional
    protected Wallet ensureWallet(UUID accountId) {
        if (accountId == null) {
            throw new IllegalArgumentException("Account ID cannot be null");
        }

        return walletRepository.findByAccountId(accountId)
                .orElseGet(() -> {
                    Wallet newWallet = Wallet.create(accountId);

                    try {
                        return walletRepository.save(newWallet);
                    } catch (DataIntegrityViolationException e) {
                        log.warn("Race condition detected: wallet already created for accountId={}", accountId);
                        // If two threads try to create the wallet simultaneously, one will fail
                        // So just fetch the existing one again
                        return walletRepository.findByAccountId(accountId)
                                .orElseThrow(() -> new IllegalStateException("Failed to ensure wallet for account " + accountId));
                    }
                });
    }
}
