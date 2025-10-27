package com.brokerx.walletservice.application;

import com.brokerx.walletservice.domain.Instrument;
import com.brokerx.walletservice.ports.in.InstrumentService;
import com.brokerx.walletservice.ports.in.dto.InstrumentDTO;
import com.brokerx.walletservice.ports.out.InstrumentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InstrumentServiceAdapter implements InstrumentService {

    private final InstrumentRepository instrumentRepository;

    public InstrumentServiceAdapter(InstrumentRepository instrumentRepository) {
        this.instrumentRepository = instrumentRepository;
    }

    @Override
    public List<InstrumentDTO> getAllInstruments() {
        List<Instrument> instruments = instrumentRepository.findAllByActive(true);

        return instruments.stream()
                .map(InstrumentDTO::fromDomain)
                .toList();
    }

    @Override
    public Instrument getInstrumentBySymbol(String symbol) {
        return instrumentRepository.findBySymbol(symbol)
                .orElseThrow(() -> new IllegalArgumentException("Instrument not found: " + symbol));
    }
}
