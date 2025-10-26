package com.brokerx.orderservice.domain;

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
public class Order {

    UUID id;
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

    public static Order create(UUID clientOrderId, UUID accountId, String symbol, Side side, OrderType type, TIF tif, long initialQuantity, BigDecimal limitPrice) {
        return new Order(
                UUID.randomUUID(),
                clientOrderId,
                accountId,
                symbol,
                side,
                type,
                tif,
                initialQuantity,
                initialQuantity,
                limitPrice,
                OrderStatus.NEW,
                Instant.now()
        );
    }
}