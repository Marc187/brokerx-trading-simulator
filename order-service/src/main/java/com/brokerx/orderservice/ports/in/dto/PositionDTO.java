package com.brokerx.orderservice.ports.in.dto;

import java.math.BigInteger;
import java.time.Instant;
import java.util.UUID;

public record PositionDTO(
        UUID id,
        UUID accountId,
        String symbol,
        BigInteger quantity,
        Instant updatedAt
) {}