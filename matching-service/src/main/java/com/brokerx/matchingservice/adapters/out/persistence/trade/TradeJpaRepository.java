package com.brokerx.matchingservice.adapters.out.persistence.trade;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TradeJpaRepository extends JpaRepository<TradeEntity, UUID> {
}
