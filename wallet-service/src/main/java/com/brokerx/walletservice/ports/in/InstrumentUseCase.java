package com.brokerx.walletservice.ports.in;

import com.brokerx.walletservice.domain.Instrument;
import com.brokerx.walletservice.ports.in.dto.InstrumentDTO;

import java.util.List;

public interface InstrumentUseCase {

    List<InstrumentDTO> getAllInstruments();

    Instrument getInstrumentBySymbol(String symbol);

}