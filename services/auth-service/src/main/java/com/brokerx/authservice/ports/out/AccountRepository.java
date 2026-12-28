package com.brokerx.authservice.ports.out;

import com.brokerx.authservice.domain.Account;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public interface AccountRepository {

  void save(Account account);

  Optional<Account> findByEmail(String email);

  Optional<Account> findByVerificationToken(String token);
}
