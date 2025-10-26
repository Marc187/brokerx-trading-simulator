package com.brokerx.matchingservice.domain;


import java.math.BigDecimal;
import java.util.UUID;

public record AcceptedOrder(
        UUID orderId,          // same as Order.id (server-generated)
        UUID clientOrderId,    // for idempotency / trace
        UUID accountId,        // for settlement
        String symbol,
        Side side,
        OrderType type,
        TIF tif,
        long quantity,
        BigDecimal limitPrice  // nullable for MARKET orders
) {
}