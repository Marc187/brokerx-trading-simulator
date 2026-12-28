package com.brokerx.walletservice.ports.in;

import com.brokerx.walletservice.ports.in.dto.InstrumentDTO;
import java.util.List;

public interface InstrumentService {

  List<InstrumentDTO> getAllInstruments();

  InstrumentDTO getInstrumentBySymbol(String symbol);

  record QuotePoint(java.time.Instant time, java.math.BigDecimal price) {}

  List<QuotePoint> history(String symbol);
}
