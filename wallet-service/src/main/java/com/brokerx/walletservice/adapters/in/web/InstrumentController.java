package com.brokerx.walletservice.adapters.in.web;

import com.brokerx.walletservice.domain.Instrument;
import com.brokerx.walletservice.ports.in.InstrumentUseCase;
import com.brokerx.walletservice.ports.in.dto.InstrumentDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
public class InstrumentController {

    private final InstrumentUseCase instrumentService;

    public InstrumentController(InstrumentUseCase instrumentService) {
        this.instrumentService = instrumentService;
    }

    @GetMapping("/instruments")
    public ResponseEntity<?> getAllInstruments() {
        List<InstrumentDTO> instruments =  instrumentService.getAllInstruments();

        return ResponseEntity.ok(instruments);
    }

    @GetMapping("/instruments/{symbol}")
    public ResponseEntity<?> getInstrument(@PathVariable String symbol) {
        Instrument instrument =  instrumentService.getInstrumentBySymbol(symbol);

        return ResponseEntity.ok(InstrumentDTO.fromDomain(instrument));
    }
}
