package com.brokerx.walletservice.adapters.out.persistence.wallet;

import com.brokerx.walletservice.domain.Wallet;
import com.brokerx.walletservice.ports.out.WalletRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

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
}
