package com.brokerx.orderservice.ports.in.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record InstrumentDTO (
        String symbol,
        String name,
        BigDecimal price,
        BigDecimal tickSize,
        BigDecimal bandPercent,
        boolean active,
        Instant createdAt
) { }