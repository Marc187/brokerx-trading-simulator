package com.brokerx.orderservice.adapters.in.web;

import com.brokerx.orderservice.domain.Instrument;
import com.brokerx.orderservice.ports.in.InstrumentUseCase;
import com.brokerx.orderservice.ports.in.dto.InstrumentDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/instruments")
public class InstrumentController {

    private final InstrumentUseCase instrumentService;

    public InstrumentController(InstrumentUseCase instrumentService) {
        this.instrumentService = instrumentService;
    }

    @GetMapping
    public ResponseEntity<?> getAll() {
        List<InstrumentDTO> instruments =  instrumentService.getAllInstruments();

        return ResponseEntity.ok(instruments);
    }
}
