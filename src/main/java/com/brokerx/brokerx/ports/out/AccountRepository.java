package com.brokerx.brokerx.ports.out;

import com.brokerx.brokerx.domain.account.Account;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountRepository {
	Account save(Account user);
	Optional<Account> findByEmail(String email);
	Optional<Account> findById(String id);
}