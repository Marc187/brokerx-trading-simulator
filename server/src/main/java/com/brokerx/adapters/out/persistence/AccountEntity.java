package com.brokerx.adapters.out.persistence;

import com.brokerx.domain.account.Account;
import com.brokerx.domain.account.AccountStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "accounts")
@Getter
@Setter
public class AccountEntity {

    @Id
    @Column(nullable = false, updatable = false, columnDefinition = "uuid")
    private UUID id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(nullable = false)
    private String status;

    @Column(name = "activated_at")
    private Instant activatedAt;

    @Column(name = "verification_token")
    private String verificationToken;

    @Column(name = "verification_expires_at")
    private Instant verificationExpiresAt;

    @Column(name = "balance", nullable = false)
    private BigDecimal balance = BigDecimal.ZERO;

    protected AccountEntity() {
    }

    public AccountEntity(
            UUID id,
            String email,
            String passwordHash,
            String firstName,
            String lastName,
            String status,
            Instant activated_at) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.firstName = firstName;
        this.lastName = lastName;
        this.status = status;
        this.activatedAt = activated_at;
    }

    public static AccountEntity fromDomain(Account account) {
        AccountEntity accountEntity = new AccountEntity();

        accountEntity.id = account.getId();
        accountEntity.email = account.getEmail();
        accountEntity.passwordHash = account.getPasswordHash();
        accountEntity.firstName = account.getFirstName();
        accountEntity.lastName = account.getLastName();
        accountEntity.status = String.valueOf(account.getStatus());
        accountEntity.activatedAt = account.getActivatedAt();
        accountEntity.verificationToken = account.getVerificationToken();
        accountEntity.verificationExpiresAt = account.getVerificationExpiresAt();
        accountEntity.balance = account.getBalance();

        return accountEntity;
    }

    public Account toDomain() {
        Account account =
                new Account(
                        this.id,
                        this.email,
                        this.passwordHash,
                        this.firstName,
                        this.lastName,
                        AccountStatus.valueOf(status),
                        this.activatedAt,
                        this.balance
                );

        account.issueVerificationToken(this.verificationToken, this.verificationExpiresAt);

        return account;
    }
}
