package com.brokerx.matchingservice.adapters.out.persistence.trade;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TradeJpaRepository extends JpaRepository<TradeEntity, UUID> {}
