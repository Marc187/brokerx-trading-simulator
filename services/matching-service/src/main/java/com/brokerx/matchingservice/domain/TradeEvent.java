package com.brokerx.matchingservice.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TradeEvent(
    UUID tradeId,
    UUID buyOrderId,
    UUID sellOrderId,
    UUID buyerAccountId,
    UUID sellerAccountId,
    String symbol,
    BigDecimal price,
    long quantity,
    long buyRemaining,
    long sellRemaining,
    Instant tradedAt) {}
