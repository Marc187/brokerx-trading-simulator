package com.brokerx.walletservice.application.usecases;

import com.brokerx.walletservice.domain.Instrument;
import com.brokerx.walletservice.ports.in.InstrumentUseCase;
import com.brokerx.walletservice.ports.in.dto.InstrumentDTO;
import com.brokerx.walletservice.ports.out.InstrumentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InstrumentService implements InstrumentUseCase {

    private final InstrumentRepository instrumentRepository;

    public InstrumentService(InstrumentRepository instrumentRepository) {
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
