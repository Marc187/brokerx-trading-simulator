package com.brokerx.authservice.application;


import com.brokerx.authservice.domain.Account;
import com.brokerx.authservice.domain.AccountStatus;
import com.brokerx.authservice.ports.in.AccountLoginService;
import com.brokerx.authservice.ports.in.dto.AccountDTO;
import com.brokerx.authservice.ports.in.dto.AccountLoginCommand;
import com.brokerx.authservice.ports.in.dto.AccountLoginResult;
import com.brokerx.authservice.ports.out.AccountRepository;
import com.brokerx.authservice.ports.out.TokenProvider;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AccountLoginServiceServiceAdapter implements AccountLoginService {
    private final AccountRepository accountRepository;
    private final TokenProvider tokenProvider;
    private final PasswordEncoder passwordEncoder;

    public AccountLoginServiceServiceAdapter(AccountRepository accountRepository, PasswordEncoder passwordEncoder, TokenProvider tokenProvider) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    @Override
    public AccountLoginResult login(AccountLoginCommand cmd) {
        Account account = accountRepository.findByEmail(cmd.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (account.getStatus() != AccountStatus.ACTIVE)
            throw new DisabledException("Account not active");

        if (!passwordEncoder.matches(cmd.password(), account.getPasswordHash()))
            throw new IllegalArgumentException("Invalid email or password");

        String token = tokenProvider.issue(
                account.getId().toString(),
                Map.of("email", account.getEmail())
        );

        AccountDTO accountDto = new AccountDTO(account.getId(), account.getEmail(), account.getFirstName(),  account.getLastName());

        return new AccountLoginResult(token, accountDto);
    }
}