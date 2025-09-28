package com.brokerx.adapters.out.persistence;

import com.brokerx.domain.account.Account;
import com.brokerx.ports.out.AccountRepository;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class AccountRepositoryAdapter implements AccountRepository {

    private final AccountJpaRepository jpa;

    public AccountRepositoryAdapter(AccountJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void save(Account account) {
        AccountEntity entity = AccountEntity.fromDomain(account);
        AccountEntity saved = jpa.save(entity);
        saved.toDomain();
    }

    @Override
    public Optional<Account> findByEmail(String email) {
        return jpa.findByEmailIgnoreCase(email).map(AccountEntity::toDomain);
    }

    @Override
    public Optional<Account> findById(UUID id) {
        return jpa.findById(id).map(AccountEntity::toDomain);
    }

    @Override
    public Optional<Account> findByVerificationToken(String token) {
        return jpa.findByVerificationToken(token).map(AccountEntity::toDomain);
    }

}
