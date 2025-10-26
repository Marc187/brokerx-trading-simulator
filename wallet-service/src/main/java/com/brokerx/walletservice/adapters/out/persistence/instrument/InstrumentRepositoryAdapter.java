package com.brokerx.walletservice.adapters.out.persistence.instrument;

import com.brokerx.walletservice.domain.Instrument;
import com.brokerx.walletservice.ports.out.InstrumentRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class InstrumentRepositoryAdapter implements InstrumentRepository {

    private final InstrumentJpaRepository jpa;

    public InstrumentRepositoryAdapter(InstrumentJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Instrument> findAllByActive(boolean active) {
        return jpa.findAllByActive(active)
                .stream()
                .map(InstrumentEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Instrument> findBySymbol(String symbol) {
        return jpa.findBySymbol(symbol).map(InstrumentEntity::toDomain);
    }
}
