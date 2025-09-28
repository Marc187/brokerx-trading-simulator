package com.brokerx.application.usecases;

import ch.qos.logback.classic.Logger;
import com.brokerx.domain.account.Account;
import com.brokerx.ports.in.DepositFunds;
import com.brokerx.ports.in.dto.DepositFundsCommand;
import com.brokerx.ports.out.AccountRepository;
import com.brokerx.ports.out.PaymentGateway;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class DepositFundsService implements DepositFunds {
    private static final Logger log = (Logger) LoggerFactory.getLogger(DepositFundsService.class);

    private static final BigDecimal MIN = new BigDecimal("10.00");
    private static final BigDecimal MAX = new BigDecimal("100000.00");

    private final AccountRepository accountRepository;
    private final PaymentGateway paymentGateway;

    public DepositFundsService(AccountRepository accountRepository, PaymentGateway paymentGateway) {
        this.accountRepository = accountRepository;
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

        Account account = accountRepository.findById(cmd.accountId()).orElseThrow(() -> new IllegalStateException("Account not active or not found"));;

        BigDecimal newBalance = account.credit(cmd.amount());
        accountRepository.save(account);

        log.info("audit.deposit.settled accountId={} amount={} newBalance={}",
                cmd.accountId(), cmd.amount(), newBalance);

        return newBalance;
    }
}
