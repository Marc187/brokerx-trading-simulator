package com.brokerx.orderservice.ports.in.dto;


import com.brokerx.orderservice.domain.*;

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
    public static OrderDTO fromDomain(Order order) {
        return new OrderDTO(
                order.getId(),
                order.getClientOrderId(),
                order.getAccountId(),
                order.getSymbol(),
                order.getSide(),
                order.getType(),
                order.getTif(),
                order.getInitialQuantity(),
                order.getRemainingQuantity(),
                order.getLimitPrice(),
                order.getStatus(),
                order.getCreatedAt()
        );
    }
}