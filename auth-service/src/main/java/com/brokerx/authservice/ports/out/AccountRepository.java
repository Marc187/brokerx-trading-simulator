package com.brokerx.authservice.ports.out;

import com.brokerx.authservice.domain.Account;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AccountRepository {
    void save(Account account);

    Optional<Account> findByEmail(String email);

    Optional<Account> findById(UUID id);

    Optional<Account> findByVerificationToken(String token);

}
