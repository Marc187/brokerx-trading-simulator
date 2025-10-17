package com.brokerx.ports.out;

import com.brokerx.domain.account.Wallet;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface WalletRepository {
    Wallet save(Wallet wallet);

    Optional<Wallet> findByAccountId(UUID accountId);
}
