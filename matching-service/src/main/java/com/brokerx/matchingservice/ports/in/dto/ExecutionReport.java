package com.brokerx.matchingservice.ports.in.dto;

import com.brokerx.matchingservice.domain.OrderStatus;
import com.brokerx.matchingservice.domain.Side;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ExecutionReport(
        UUID tradeId,
        String symbol,
        BigDecimal price,
        long quantity,
        Side side,
        long remainingQuantity,
        OrderStatus statusAfter,
        Instant timestamp
) {
}
//void recordExecutionReport(
//        UUID orderId,
//        UUID tradeId,          // idempotency key
//        BigDecimal price,
//        long quantity,         // this trade’s qty only
//        String liquidity,      // "MAKER" | "TAKER"
//        Instant timestamp
//);