package com.brokerx.authservice.application;

import com.brokerx.authservice.domain.Account;
import com.brokerx.authservice.ports.in.AccountRegistrationService;
import com.brokerx.authservice.ports.in.dto.AccountRegistrationCommand;
import com.brokerx.authservice.ports.out.AccountRepository;
import com.brokerx.authservice.ports.out.NotificationPort;
import com.brokerx.authservice.ports.out.WalletServicePort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class AccountRegistrationServiceServiceAdapter implements AccountRegistrationService {

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final NotificationPort notificationPort;
    private final WalletServicePort walletService;

    public AccountRegistrationServiceServiceAdapter(
            AccountRepository accountRepository,
            PasswordEncoder passwordEncoder,
            NotificationPort notificationPort,
            WalletServicePort walletService) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.notificationPort = notificationPort;
        this.walletService = walletService;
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
        UUID accoundId = account.getId();

        if (account.isActive()) {
            walletService.createWalletForAccount(accoundId);
            return true;
        }

        Instant expiresAt = account.getVerificationExpiresAt();
        if (expiresAt == null || expiresAt.isBefore(Instant.now())) return false;

        account.activate(token);
        accountRepository.save(account);
        walletService.createWalletForAccount(accoundId);

        return true;
    }

}