package com.brokerx.matchingservice.adapters.out.persistence.trade;

import com.brokerx.matchingservice.domain.Trade;
import com.brokerx.matchingservice.ports.out.TradeRepository;
import org.springframework.stereotype.Repository;

@Repository
public class TradeRepositoryAdapter implements TradeRepository {

    private final TradeJpaRepository jpa;

    public TradeRepositoryAdapter(TradeJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Trade save(Trade trade) {
        return jpa.save(TradeEntity.fromDomain(trade)).toDomain();
    }
}
