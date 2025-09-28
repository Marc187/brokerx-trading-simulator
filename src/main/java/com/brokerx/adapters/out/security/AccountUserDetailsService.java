package com.brokerx.adapters.out.security;


import com.brokerx.adapters.out.persistence.AccountEntity;
import com.brokerx.adapters.out.persistence.AccountJpaRepository;
import com.brokerx.domain.account.AccountStatus;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountUserDetailsService implements UserDetailsService {

    private final AccountJpaRepository repo;

    public AccountUserDetailsService(AccountJpaRepository repo) {
        this.repo = repo;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        AccountEntity a = repo.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (!AccountStatus.ACTIVE.toString().equals(a.getStatus())) {
            throw new DisabledException("Account not active");
        }

        return new User(
                a.getEmail(),
                a.getPasswordHash(),
                List.of()
        );
    }
}