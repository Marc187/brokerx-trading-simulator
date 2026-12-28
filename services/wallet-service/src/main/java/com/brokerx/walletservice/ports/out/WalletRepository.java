package com.brokerx.walletservice.ports.out;

import com.brokerx.walletservice.domain.Wallet;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public interface WalletRepository {
  Wallet save(Wallet wallet);

  /** Return a wallet with an exclusive row lock until the caller's transaction completes. */
  Wallet lockOrCreate(UUID accountId);

  Optional<Wallet> findByAccountId(UUID accountId);
}
