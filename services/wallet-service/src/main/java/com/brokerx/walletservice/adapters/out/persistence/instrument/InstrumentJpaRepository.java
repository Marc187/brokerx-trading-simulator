package com.brokerx.walletservice.adapters.out.persistence.instrument;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InstrumentJpaRepository extends JpaRepository<InstrumentEntity, String> {

  List<InstrumentEntity> findAllByActive(boolean active);

  Optional<InstrumentEntity> findBySymbol(String symbol);
}
