package com.brokerx.application.usecases;

import ch.qos.logback.classic.Logger;
import com.brokerx.domain.account.Wallet;
import com.brokerx.ports.in.WalletUseCase;
import com.brokerx.ports.in.dto.DepositFundsCommand;
import com.brokerx.ports.out.PaymentGateway;
import com.brokerx.ports.out.WalletRepository;
import org.slf4j.LoggerFactory;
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

        Wallet wallet = walletRepository.findByAccountId(cmd.accountId()).orElseThrow(() -> new IllegalStateException("Wallet not found."));;
        Wallet newWallet = wallet.deposit(cmd.amount());
        walletRepository.save(newWallet);

        return newWallet.getBalance();
    }

    @Override
    public Wallet getWalletByAccountId(UUID accountId) {
        if (accountId == null) {
            throw new IllegalArgumentException("Account ID cannot be null");
        }

        return walletRepository.findByAccountId(accountId)
                .orElseThrow(() -> new IllegalStateException("Wallet not found for account " + accountId));
    }
}
