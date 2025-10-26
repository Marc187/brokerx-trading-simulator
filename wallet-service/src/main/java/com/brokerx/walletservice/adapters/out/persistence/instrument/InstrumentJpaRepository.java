package com.brokerx.walletservice.adapters.out.persistence.instrument;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InstrumentJpaRepository extends JpaRepository<InstrumentEntity, UUID> {

    List<InstrumentEntity> findAllByActive(boolean active);

    Optional<InstrumentEntity> findBySymbol(String symbol);

}