package com.brokerx.matchingservice.adapters.out.persistence.trade;

import com.brokerx.matchingservice.domain.Trade;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "trades")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TradeEntity {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(name = "buy_order_id", nullable = false)
    private UUID buyOrderId;

    @Column(name = "sell_order_id", nullable = false)
    private UUID sellOrderId;

    @Column(nullable = false, length = 32)
    private String symbol;

    @Column(nullable = false, precision = 18, scale = 4)
    private BigDecimal price;

    @Column(nullable = false)
    private Long quantity;

    @Column(name = "traded_at", nullable = false)
    private Instant tradedAt;


    public Trade toDomain() {
        return Trade.builder()
                .id(id)
                .buyOrderId(buyOrderId)
                .sellOrderId(sellOrderId)
                .symbol(symbol)
                .price(price)
                .quantity(quantity)
                .tradedAt(tradedAt)
                .build();
    }

    public static TradeEntity fromDomain(Trade trade) {
        if (trade == null) {
            return null;
        }

        return TradeEntity.builder()
                .id(trade.getId())
                .buyOrderId(trade.getBuyOrderId())
                .sellOrderId(trade.getSellOrderId())
                .symbol(trade.getSymbol())
                .price(trade.getPrice())
                .quantity(trade.getQuantity())
                .tradedAt(trade.getTradedAt())
                .build();
    }
}
