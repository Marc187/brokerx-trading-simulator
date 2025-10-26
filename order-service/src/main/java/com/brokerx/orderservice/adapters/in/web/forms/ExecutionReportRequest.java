package com.brokerx.orderservice.adapters.in.web.forms;

import com.brokerx.orderservice.domain.OrderStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record ExecutionReportRequest(
        UUID orderId,
        UUID tradeId,
        BigDecimal price,
        long quantity,
        long remainingQuantity,
        OrderStatus newStatus
) {
}