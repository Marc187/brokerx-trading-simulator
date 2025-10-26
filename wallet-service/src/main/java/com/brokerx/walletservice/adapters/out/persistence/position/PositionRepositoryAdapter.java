package com.brokerx.walletservice.adapters.out.persistence.position;

import com.brokerx.walletservice.domain.Position;
import com.brokerx.walletservice.ports.out.PositionRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class PositionRepositoryAdapter implements PositionRepository {

    private final PositionJpaRepository jpa;

    public PositionRepositoryAdapter(PositionJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Position> getPositionsByAccountId(UUID accountId) {
        return jpa.findAllByAccountId(accountId)
                .stream()
                .map(PositionEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Position> getPositionByAccountIdAndSymbol(UUID accountId, String symbol) {
        return Optional.ofNullable(jpa.findByAccountIdAndSymbol(accountId, symbol).toDomain());
    }
}
