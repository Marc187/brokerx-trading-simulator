package com.brokerx.walletservice.adapters.out.persistence.wallet;

import com.brokerx.walletservice.domain.Wallet;
import com.brokerx.walletservice.ports.out.WalletRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class WalletRepositoryAdapter implements WalletRepository {

  private final WalletJpaRepository jpa;

  public WalletRepositoryAdapter(WalletJpaRepository jpa) {
    this.jpa = jpa;
  }

  @Override
  public Wallet save(Wallet wallet) {
    WalletEntity entity = WalletEntity.fromDomain(wallet);
    jpa.save(entity);
    return wallet;
  }

  @Override
  public Optional<Wallet> findByAccountId(UUID accountId) {
    return jpa.findByAccountId(accountId).map(WalletEntity::toDomain);
  }

  @Override
  public Wallet lockOrCreate(UUID accountId) {
    return jpa.findLockedByAccountId(accountId)
        .orElseGet(
            () -> {
              // A concurrent first deposit may create this wallet before we can insert it.
              // ON CONFLICT keeps our transaction usable; re-read the winner under lock.
              jpa.insertIfAbsent(UUID.randomUUID(), accountId);
              return jpa.findLockedByAccountId(accountId).orElseThrow();
            })
        .toDomain();
  }
}
