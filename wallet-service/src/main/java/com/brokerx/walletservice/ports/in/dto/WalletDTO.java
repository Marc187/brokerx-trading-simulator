package com.brokerx.walletservice.ports.in.dto;

import com.brokerx.walletservice.domain.Wallet;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record WalletDTO(
        UUID id,
        UUID accountId,
        BigDecimal balance,
        Instant createdAt
) {

    public static WalletDTO fromDomain(Wallet wallet) {
        return new WalletDTO(
                wallet.getId(),
                wallet.getAccountId(),
                wallet.getBalance(),
                wallet.getCreatedAt()
        );
    }
}
