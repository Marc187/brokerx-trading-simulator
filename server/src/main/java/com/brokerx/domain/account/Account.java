package com.brokerx.domain.account;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
public class Account {
    private final UUID id;
    private final String email;
    private final String passwordHash;
    private final String firstName;
    private final String lastName;
    private AccountStatus status;
    @Setter
    private Instant activatedAt;
    private String verificationToken;
    private Instant verificationExpiresAt;

    public Account(
            UUID uuid,
            String email,
            String passwordHash,
            String firstName,
            String lastName,
            AccountStatus status,
            Instant activatedAt) {
        this.id = uuid;
        this.email = email;
        this.passwordHash = passwordHash;
        this.firstName = firstName;
        this.lastName = lastName;
        this.status = status;
        this.activatedAt = activatedAt;
    }

    public void issueVerificationToken(String token, Instant expiresAt) {
        this.verificationToken = token;
        this.verificationExpiresAt = expiresAt;
    }

    public boolean canActivateWith(String token, Instant now) {
        return token != null
                && token.equals(this.verificationToken)
                && this.verificationExpiresAt != null
                && now.isBefore(this.verificationExpiresAt);
    }

    public static Account createPending(
            String email, String passwordHash, String firstName, String lastName) {
        return new Account(
                UUID.randomUUID(), email, passwordHash, firstName, lastName, AccountStatus.PENDING, null);
    }

    public void activate() {
        if (this.status != AccountStatus.PENDING) {
            throw new IllegalStateException("Only PENDING accounts can be activated");
        }

        this.status = AccountStatus.ACTIVE;
        this.activatedAt = Instant.now();
        this.verificationToken = null;
        this.verificationExpiresAt = null;
    }

    public void reject() {
        this.status = AccountStatus.REJECTED;
    }
}
