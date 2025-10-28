package com.brokerx.walletservice.adapters.out.persistence.wallet;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletJpaRepository extends JpaRepository<WalletEntity, UUID> {
  Optional<WalletEntity> findByAccountId(UUID accountId);
}
