package com.brokerx.brokerx.adapters.persistence;

import com.brokerx.brokerx.adapters.persistence.entities.AccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface AccountRepository extends JpaRepository<AccountEntity, UUID> {}