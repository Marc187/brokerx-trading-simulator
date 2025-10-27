package com.brokerx.authservice.ports.out;

import com.brokerx.authservice.domain.Account;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountRepository {

    void save(Account account);

    Optional<Account> findByEmail(String email);

    Optional<Account> findByVerificationToken(String token);

}
