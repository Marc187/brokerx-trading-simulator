package com.brokerx.adapters.out.security;

import com.brokerx.adapters.out.persistence.AccountEntity;
import com.brokerx.adapters.out.persistence.AccountJpaRepository;
import com.brokerx.domain.account.AccountStatus;

import java.util.List;
import java.util.UUID;

import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AccountUserDetailsService implements UserDetailsService {

    private final AccountJpaRepository repo;

    public AccountUserDetailsService(AccountJpaRepository repo) {
        this.repo = repo;
    }

    @Override
    public AccountUserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        AccountEntity accountEntity =
                repo.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (!AccountStatus.ACTIVE.toString().equals(accountEntity.getStatus())) {
            throw new DisabledException("Account not active");
        }

        UUID id = accountEntity.getId();
        String password = accountEntity.getPasswordHash();

        return new AccountUserDetails(id, email, password, List.of(), true);
    }
}
