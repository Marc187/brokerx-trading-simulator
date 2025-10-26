package com.brokerx.walletservice.adapters.out.persistence.wallet;


import com.brokerx.walletservice.domain.Wallet;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Entity
@Table(name = "wallets")
public class WalletEntity {

    @Id
    @Column(nullable = false, updatable = false, columnDefinition = "uuid")
    private UUID id;

    @Setter
    @Column(name = "account_id", nullable = false, unique = true)
    private UUID accountId;

    @Setter
    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "TIMESTAMPTZ DEFAULT NOW()")
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = Instant.now(); // safety net
    }

    public WalletEntity() {}

    public WalletEntity(UUID accountId, BigDecimal balance) {
        this.accountId = accountId;
        this.balance = balance;
    }

    public static WalletEntity fromDomain(Wallet wallet) {
        WalletEntity entity = new WalletEntity();
        entity.id = wallet.getId();
        entity.accountId = wallet.getAccountId();
        entity.balance = wallet.getBalance();
        entity.createdAt = wallet.getCreatedAt();
        return entity;
    }

    public Wallet toDomain() {
        return new Wallet(id, accountId, balance, createdAt);
    }
}
