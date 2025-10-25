package com.brokerx.walletservice.ports.out;

import com.brokerx.walletservice.domain.Wallet;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface WalletRepository {
    Wallet save(Wallet wallet);

    Optional<Wallet> findByAccountId(UUID accountId);
}
