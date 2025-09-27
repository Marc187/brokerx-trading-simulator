package com.brokerx.ports.out;

import com.brokerx.domain.account.Account;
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