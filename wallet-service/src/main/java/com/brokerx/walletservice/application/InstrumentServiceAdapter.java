package com.brokerx.walletservice.application;

import com.brokerx.walletservice.domain.Instrument;
import com.brokerx.walletservice.ports.in.InstrumentService;
import com.brokerx.walletservice.ports.in.dto.InstrumentDTO;
import com.brokerx.walletservice.ports.out.InstrumentRepository;
import java.util.List;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class InstrumentServiceAdapter implements InstrumentService {

  private final InstrumentRepository instrumentRepository;

  public InstrumentServiceAdapter(InstrumentRepository instrumentRepository) {
    this.instrumentRepository = instrumentRepository;
  }

  @Override
  @Cacheable("allInstruments")
  public List<InstrumentDTO> getAllInstruments() {
    List<Instrument> instruments = instrumentRepository.findAllByActive(true);

    return instruments.stream().map(InstrumentDTO::fromDomain).toList();
  }

  @Override
  public InstrumentDTO getInstrumentBySymbol(String symbol) {
    Instrument instrument =
        instrumentRepository
            .findBySymbol(symbol)
            .orElseThrow(() -> new IllegalArgumentException("Instrument not found: " + symbol));

    return InstrumentDTO.fromDomain(instrument);
  }
}
