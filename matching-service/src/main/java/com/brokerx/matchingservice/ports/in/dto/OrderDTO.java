package com.brokerx.matchingservice.ports.in.dto;

import com.brokerx.matchingservice.domain.OrderStatus;
import com.brokerx.matchingservice.domain.OrderType;
import com.brokerx.matchingservice.domain.Side;
import com.brokerx.matchingservice.domain.TIF;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderDTO(
        UUID id,
        UUID clientOrderId,
        UUID accountId,
        String symbol,
        Side side,
        OrderType type,
        TIF tif,
        long initialQuantity,
        long remainingQuantity,
        BigDecimal limitPrice,
        OrderStatus status,
        Instant createdAt
) {
}