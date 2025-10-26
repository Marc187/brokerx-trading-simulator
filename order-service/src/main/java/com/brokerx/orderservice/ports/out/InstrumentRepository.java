package com.brokerx.orderservice.ports.out;

import com.brokerx.orderservice.domain.Instrument;

import java.util.List;
import java.util.Optional;

public interface InstrumentRepository {

    List<Instrument> findAllByActive(boolean active);

    Optional<Instrument> findBySymbol(String symbol);

}
