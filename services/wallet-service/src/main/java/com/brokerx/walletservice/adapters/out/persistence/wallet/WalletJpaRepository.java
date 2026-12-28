package com.brokerx.walletservice.adapters.out.persistence.wallet;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WalletJpaRepository extends JpaRepository<WalletEntity, UUID> {
  Optional<WalletEntity> findByAccountId(UUID accountId);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<WalletEntity> findLockedByAccountId(UUID accountId);

  @Modifying
  @Query(
      value =
          "INSERT INTO wallets (id, account_id) VALUES (:id, :account) ON CONFLICT (account_id) DO NOTHING",
      nativeQuery = true)
  void insertIfAbsent(@Param("id") UUID id, @Param("account") UUID account);
}
