package com.brokerx.walletservice.application;

import com.brokerx.walletservice.domain.Instrument;
import com.brokerx.walletservice.ports.in.InstrumentService;
import com.brokerx.walletservice.ports.in.dto.InstrumentDTO;
import com.brokerx.walletservice.ports.out.InstrumentRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class InstrumentServiceAdapter implements InstrumentService {

  private final InstrumentRepository instrumentRepository;

  public InstrumentServiceAdapter(InstrumentRepository instrumentRepository) {
    this.instrumentRepository = instrumentRepository;
  }

  @Override
  public List<InstrumentDTO> getAllInstruments() {
    List<Instrument> instruments = instrumentRepository.findAllByActive(true);

    long tick = SimulatedQuotes.tick(Instant.now());
    return instruments.stream().map(asset -> SimulatedQuotes.quote(asset, tick)).toList();
  }

  @Override
  public InstrumentDTO getInstrumentBySymbol(String symbol) {
    return SimulatedQuotes.quote(find(symbol), SimulatedQuotes.tick(Instant.now()));
  }

  @Override
  public List<QuotePoint> history(String symbol) {
    return SimulatedQuotes.history(find(symbol), SimulatedQuotes.tick(Instant.now()));
  }

  private Instrument find(String symbol) {
    return instrumentRepository
        .findBySymbol(symbol)
        .orElseThrow(() -> new IllegalArgumentException("Instrument not found: " + symbol));
  }
}
