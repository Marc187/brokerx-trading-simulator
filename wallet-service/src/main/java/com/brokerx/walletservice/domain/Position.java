package com.brokerx.walletservice.domain;

import lombok.*;
import java.math.BigInteger;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Position {

    private UUID id;
    private UUID accountId;
    private String symbol;
    private BigInteger quantity;
    private Instant updatedAt;

    public void addQuantity(BigInteger amount) {
        if (amount.signum() < 0)
            throw new IllegalArgumentException("Amount must be positive");

        this.quantity = this.quantity.add(amount);
        this.updatedAt = Instant.now();
    }

    public void subtractQuantity(BigInteger amount) {
        if (amount.signum() < 0)
            throw new IllegalArgumentException("Amount must be positive");

        if (this.quantity.compareTo(amount) < 0)
            throw new IllegalStateException("Insufficient quantity");

        this.quantity = this.quantity.subtract(amount);
        this.updatedAt = Instant.now();
    }
}
