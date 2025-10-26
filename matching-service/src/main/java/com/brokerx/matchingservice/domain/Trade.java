package com.brokerx.matchingservice.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Trade {

    private UUID id;
    private UUID buyOrderId;
    private UUID sellOrderId;
    private String symbol;
    private BigDecimal price;
    private Long quantity;
    private Instant tradedAt;

    public static Trade create(UUID buyOrderId, UUID sellOrderId, String symbol, BigDecimal price, Long quantity) {
        return Trade.builder()
                .id(UUID.randomUUID())
                .buyOrderId(buyOrderId)
                .sellOrderId(sellOrderId)
                .symbol(symbol)
                .price(price)
                .quantity(quantity)
                .tradedAt(Instant.now())
                .build();
    }
}
