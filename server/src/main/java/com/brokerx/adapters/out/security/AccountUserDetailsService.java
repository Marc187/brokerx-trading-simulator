package com.brokerx.adapters.out.security;

import com.brokerx.adapters.out.persistence.AccountEntity;
import com.brokerx.adapters.out.persistence.AccountJpaRepository;
import com.brokerx.domain.account.Account;
import com.brokerx.domain.account.AccountStatus;

import java.util.List;
import java.util.UUID;

import com.brokerx.ports.out.AccountRepository;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AccountUserDetailsService implements UserDetailsService {

    private final AccountRepository accountRepository;

    public AccountUserDetailsService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public AccountUserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Account account =
                accountRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("Account not found"));

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new DisabledException("Account not active");
        }

        UUID id = account.getId();
        String password = account.getPasswordHash();

        return new AccountUserDetails(id, email, password, List.of(), true);
    }
}
