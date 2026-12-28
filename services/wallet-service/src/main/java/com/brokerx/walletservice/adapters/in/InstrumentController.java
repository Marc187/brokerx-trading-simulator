package com.brokerx.walletservice.adapters.in;

import com.brokerx.walletservice.ports.in.InstrumentService;
import com.brokerx.walletservice.ports.in.dto.InstrumentDTO;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/instruments")
public class InstrumentController {

  private final InstrumentService instrumentService;

  public InstrumentController(InstrumentService instrumentService) {
    this.instrumentService = instrumentService;
  }

  @GetMapping
  public ResponseEntity<?> getAllInstruments() {
    log.info("[InstrumentController] Received request: GET /instruments/");
    log.info("[InstrumentController] Fetching all instruments");

    List<InstrumentDTO> instruments = instrumentService.getAllInstruments();

    return ResponseEntity.ok(instruments);
  }

  @GetMapping("/{symbol}")
  public ResponseEntity<?> getInstrument(@PathVariable String symbol) {
    log.info("[InstrumentController] Received request: GET /instruments/{}", symbol);
    log.info("[InstrumentController] Fetching instrument with symbol={}", symbol);

    InstrumentDTO instrument = instrumentService.getInstrumentBySymbol(symbol);

    return ResponseEntity.ok(instrument);
  }

  @GetMapping("/{symbol}/history")
  public ResponseEntity<?> history(@PathVariable String symbol) {
    try {
      return ResponseEntity.ok()
          .cacheControl(org.springframework.http.CacheControl.noStore())
          .body(instrumentService.history(symbol));
    } catch (IllegalArgumentException missing) {
      return ResponseEntity.notFound().build();
    }
  }
}
