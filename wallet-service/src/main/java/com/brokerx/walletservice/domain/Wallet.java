package com.brokerx.walletservice.domain;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class Wallet {

    private UUID id;
    private UUID accountId;
    private BigDecimal balance;
    private Instant createdAt;

    public Wallet(UUID id, UUID accountId, BigDecimal balance, Instant createdAt) {
        this.id = id;
        this.accountId = accountId;
        this.balance = balance;
        this.createdAt = createdAt;
    }

    public static Wallet create(UUID accountId) {
        return new Wallet(UUID.randomUUID(), accountId, BigDecimal.ZERO, Instant.now());
    }

    public void deposit(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }

        balance = balance.add(amount);
    }

    public void withdraw(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdraw amount must be positive");
        }

        if (balance.compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient balance for withdrawal");
        }

        balance = balance.subtract(amount);
    }
}
