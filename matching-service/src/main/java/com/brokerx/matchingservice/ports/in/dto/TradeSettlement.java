package com.brokerx.matchingservice.ports.in.dto;


import com.brokerx.matchingservice.domain.Side;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TradeSettlement(
        UUID tradeId,
        UUID accountId,
        String symbol,
        Side side,
        BigDecimal price,
        long quantity,
        Instant tradedAt
) {}