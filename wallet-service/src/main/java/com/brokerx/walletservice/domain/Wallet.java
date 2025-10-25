package com.brokerx.walletservice.domain;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
public class Wallet {

    private final UUID id;
    private final UUID accountId;
    private final BigDecimal balance;
    private final Instant createdAt;

    public Wallet(UUID id, UUID accountId, BigDecimal balance, Instant createdAt) {
        this.id = id;
        this.accountId = accountId;
        this.balance = balance;
        this.createdAt = createdAt;
    }

    public static Wallet create(UUID accountId) {
        return new Wallet(UUID.randomUUID(), accountId, BigDecimal.ZERO, Instant.now());
    }

    public Wallet deposit(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        return new Wallet(id, accountId, balance.add(amount), createdAt);
    }
}
