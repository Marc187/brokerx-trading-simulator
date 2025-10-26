package com.brokerx.matchingservice.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderWorking {

    UUID orderId;
    UUID clientOrderId;
    UUID accountId;
    String symbol;
    Side side;
    OrderType type;
    TIF tif;
    long initialQuantity;
    long remainingQuantity;
    BigDecimal limitPrice;
    OrderStatus status;
    Instant createdAt;

    public void applyFill(long executedQuantity) {
        if (executedQuantity <= 0) throw new IllegalArgumentException("Executed quantity must be > 0");
        if (executedQuantity > remainingQuantity)
            throw new IllegalArgumentException("Executed quantity exceeds remaining quantity");

        this.remainingQuantity -= executedQuantity;
        if (this.remainingQuantity == 0) {
            this.status = OrderStatus.FILLED;
        } else {
            this.status = OrderStatus.PARTIALLY_FILLED;
        }
    }

    public void cancel() {
        this.status = OrderStatus.CANCELED;
    }
}
