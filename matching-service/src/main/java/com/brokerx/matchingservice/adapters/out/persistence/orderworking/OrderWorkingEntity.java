package com.brokerx.matchingservice.adapters.out.persistence.orderworking;

import com.brokerx.matchingservice.domain.*;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "orders_working")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderWorkingEntity {

    @Id
    @Column(name = "order_id", nullable = false, updatable = false)
    private UUID orderId;

    @Column(name = "client_order_id", nullable = false, updatable = false)
    private UUID clientOrderId;

    @Column(name = "account_id", nullable = false, updatable = false)
    private UUID accountId;

    @Column(name = "symbol", nullable = false, length = 16)
    private String symbol;

    @Enumerated(EnumType.STRING)
    @Column(name = "side", nullable = false, length = 8)
    private Side side;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 8)
    private OrderType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "tif", nullable = false, length = 8)
    private TIF tif;

    @Column(name = "initial_quantity", nullable = false)
    private long initialQuantity;

    @Column(name = "remaining_quantity", nullable = false)
    private long remainingQuantity;

    @Column(name = "limit_price", precision = 18, scale = 2)
    private BigDecimal limitPrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private OrderStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;


    public OrderWorking toDomain() {
        return new OrderWorking(
                orderId,
                clientOrderId,
                accountId,
                symbol,
                side,
                type,
                tif,
                initialQuantity,
                remainingQuantity,
                limitPrice,
                status,
                createdAt
        );
    }

    public static OrderWorkingEntity fromDomain(OrderWorking domain) {
        return OrderWorkingEntity.builder()
                .orderId(domain.getOrderId())
                .clientOrderId(domain.getClientOrderId())
                .accountId(domain.getAccountId())
                .symbol(domain.getSymbol())
                .side(domain.getSide())
                .type(domain.getType())
                .tif(domain.getTif())
                .initialQuantity(domain.getInitialQuantity())
                .remainingQuantity(domain.getRemainingQuantity())
                .limitPrice(domain.getLimitPrice())
                .status(domain.getStatus())
                .createdAt(domain.getCreatedAt())
                .build();
    }
}
