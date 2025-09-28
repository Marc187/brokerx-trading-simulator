package com.brokerx.ports.out;

import com.brokerx.domain.account.Account;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public interface AccountRepository {
  void save(Account account);

  Optional<Account> findByEmail(String email);

  Optional<Account> findById(UUID id);

  Optional<Account> findByVerificationToken(String token);
}
