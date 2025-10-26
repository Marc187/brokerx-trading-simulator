package com.brokerx.walletservice.ports.in.dto;


import java.math.BigInteger;
import java.time.Instant;
import java.util.UUID;

import com.brokerx.walletservice.domain.Position;

public record PositionDTO(
        UUID id,
        UUID accountId,
        String symbol,
        BigInteger quantity,
        Instant updatedAt
) {
    public static PositionDTO fromDomain(Position position) {
        if (position == null) return null;
        return new PositionDTO(
                position.getId(),
                position.getAccountId(),
                position.getSymbol(),
                position.getQuantity(),
                position.getUpdatedAt()
        );
    }

    public static PositionDTO zero(UUID accountId, String symbol) {
        return new PositionDTO(null, accountId, symbol, BigInteger.ZERO, null);
    }
}
