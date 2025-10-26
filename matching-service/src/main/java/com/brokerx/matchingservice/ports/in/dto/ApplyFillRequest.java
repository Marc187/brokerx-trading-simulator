package com.brokerx.matchingservice.ports.in.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ApplyFillRequest(
        UUID tradeId,
        String symbol,
        BigDecimal price,
        long quantity,
        UUID buyerAccountId,
        UUID sellerAccountId,
        Instant tradedAt
) {
}
