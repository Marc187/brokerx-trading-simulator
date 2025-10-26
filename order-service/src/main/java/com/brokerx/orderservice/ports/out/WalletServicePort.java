package com.brokerx.orderservice.ports.out;

import com.brokerx.orderservice.ports.in.dto.InstrumentDTO;
import com.brokerx.orderservice.ports.in.dto.PositionDTO;

import java.math.BigDecimal;
import java.util.UUID;

public interface WalletServicePort {

    BigDecimal getBalance(UUID accountId);

    InstrumentDTO getInstrumentBySymbol(String symbol);

    PositionDTO getPosition(UUID accountId, String instrumentSymbol);

}