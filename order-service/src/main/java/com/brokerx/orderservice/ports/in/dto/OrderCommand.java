package com.brokerx.orderservice.ports.in.dto;

import com.brokerx.orderservice.domain.Side;
import com.brokerx.orderservice.domain.OrderType;
import com.brokerx.orderservice.domain.TIF;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderCommand (
        UUID clientOrderId,
        UUID accountId,
        String symbol,
        Side side,
        OrderType orderType,
        TIF tif,
        int quantity,
        BigDecimal limitPrice
) {}
