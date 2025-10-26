package com.brokerx.orderservice.ports.in;

import com.brokerx.orderservice.domain.Instrument;
import com.brokerx.orderservice.ports.in.dto.InstrumentDTO;

import java.util.List;

public interface InstrumentUseCase {

    List<InstrumentDTO> getAllInstruments();

    Instrument getInstrumentBySymbol(String symbol);

}