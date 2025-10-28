package com.brokerx.authservice.adapters.out.persistence;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountJpaRepository extends JpaRepository<AccountEntity, UUID> {
  Optional<AccountEntity> findByEmailIgnoreCase(String email);

  Optional<AccountEntity> findByVerificationToken(String token);
}
