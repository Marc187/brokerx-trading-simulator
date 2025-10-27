package com.brokerx.walletservice.adapters.in;

import com.brokerx.walletservice.domain.Instrument;
import com.brokerx.walletservice.ports.in.InstrumentService;
import com.brokerx.walletservice.ports.in.dto.InstrumentDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/instruments")
public class InstrumentController {

    private final InstrumentService instrumentService;

    public InstrumentController(InstrumentService instrumentService) {
        this.instrumentService = instrumentService;
    }

    @GetMapping("/")
    public ResponseEntity<?> getAllInstruments() {
        List<InstrumentDTO> instruments =  instrumentService.getAllInstruments();

        return ResponseEntity.ok(instruments);
    }

    @GetMapping("/{symbol}")
    public ResponseEntity<?> getInstrument(@PathVariable String symbol) {
        Instrument instrument =  instrumentService.getInstrumentBySymbol(symbol);

        return ResponseEntity.ok(InstrumentDTO.fromDomain(instrument));
    }
}
