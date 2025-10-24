package com.brokerx.authservice.application.usecases;

import com.brokerx.authservice.domain.Account;
import com.brokerx.authservice.ports.in.AccountRegistration;
import com.brokerx.authservice.ports.in.dto.AccountRegistrationCommand;
import com.brokerx.authservice.ports.out.AccountRepository;
import com.brokerx.authservice.ports.out.NotificationPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class AccountRegistrationService implements AccountRegistration {

    private final AccountRepository accountRepository;
//    private final WalletRepository walletRepository;
    private final PasswordEncoder passwordEncoder;
    private final NotificationPort notificationPort;

    public AccountRegistrationService(
            AccountRepository accountRepository,
//            WalletRepository walletRepository,
            PasswordEncoder passwordEncoder,
            NotificationPort notificationPort) {
        this.accountRepository = accountRepository;
//        this.walletRepository = walletRepository;
        this.passwordEncoder = passwordEncoder;
        this.notificationPort = notificationPort;
    }

    @Override
    public void register(AccountRegistrationCommand command) {
        accountRepository
                .findByEmail(command.email())
                .ifPresent(
                        u -> {
                            throw new IllegalArgumentException("Email " + command.email() + " already in use.");
                        });

        String hashedPassword = passwordEncoder.encode(command.password());
        Account account =
                Account.createPending(
                        command.email(), hashedPassword, command.firstName(), command.lastName());

        String token = UUID.randomUUID().toString();
        Instant expiresAt = Instant.now().plus(Duration.ofHours(24));
        account.issueVerificationToken(token, expiresAt);
        notificationPort.sendVerificationEmail(account.getEmail(), token);

        accountRepository.save(account);
    }

    @Override
    @Transactional
    public boolean confirmVerification(String token) {
        Optional<Account> maybeAccount = accountRepository.findByVerificationToken(token);

        if (maybeAccount.isEmpty()) return false;

        Account account = maybeAccount.get();
//        UUID accountId = account.getId(); // TODO ADD BACK WALLET CREATION

//        if (account.isActive()) {
//            walletRepository.findByAccountId(accountId).orElseGet(() -> walletRepository.save(Wallet.create(accountId)));
//            return true;
//        }
//
        Instant expiresAt = account.getVerificationExpiresAt();
        if (expiresAt == null || expiresAt.isBefore(Instant.now())) return false;
//
        account.activate(token);
        accountRepository.save(account);
//        walletRepository.findByAccountId(accountId).orElseGet(() -> walletRepository.save(Wallet.create(accountId)));

        return true;
    }

}