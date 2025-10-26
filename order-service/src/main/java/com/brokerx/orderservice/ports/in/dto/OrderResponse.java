package com.brokerx.orderservice.ports.in.dto;

import com.brokerx.orderservice.domain.OrderStatus;

import java.util.UUID;

public record OrderResponse(
        UUID orderId,
        OrderStatus status,
        String reason
) {}