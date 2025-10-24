package com.brokerx.authservice.adapters.out.persistence;

import com.brokerx.authservice.domain.Account;
import com.brokerx.authservice.ports.out.AccountRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class AccountRepositoryAdapter implements AccountRepository {

    private final AccountJpaRepository jpa;

    public AccountRepositoryAdapter(AccountJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void save(Account account) {
        AccountEntity entity = AccountEntity.fromDomain(account);
        jpa.save(entity);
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
