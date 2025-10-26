package com.brokerx.walletservice.ports.out;

import com.brokerx.walletservice.domain.Instrument;

import java.util.List;
import java.util.Optional;

public interface InstrumentRepository {

    List<Instrument> findAllByActive(boolean active);

    Optional<Instrument> findBySymbol(String symbol);

}
