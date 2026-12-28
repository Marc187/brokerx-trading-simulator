package com.brokerx.walletservice.adapters.out.persistence.position;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PositionJpaRepository extends JpaRepository<PositionEntity, UUID> {

  List<PositionEntity> findAllByAccountId(UUID accountId);

  PositionEntity findByAccountIdAndSymbol(UUID accountId, String symbol);
}
