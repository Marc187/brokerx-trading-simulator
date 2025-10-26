package com.brokerx.orderservice.ports.in.dto;

import com.brokerx.orderservice.domain.Instrument;

import java.math.BigDecimal;
import java.time.Instant;

public record InstrumentDTO(
        String symbol,
        String name,
        BigDecimal price,
        BigDecimal tickSize,
        BigDecimal bandPercent,
        boolean active,
        Instant createdAt
) {
    public static InstrumentDTO fromDomain(Instrument instrument) {
        return new InstrumentDTO(
                instrument.getSymbol(),
                instrument.getName(),
                instrument.getPrice(),
                instrument.getTickSize(),
                instrument.getBandPercent(),
                instrument.isActive(),
                instrument.getCreatedAt()
        );
    }
}