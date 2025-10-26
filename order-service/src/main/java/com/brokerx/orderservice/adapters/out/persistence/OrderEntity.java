package com.brokerx.orderservice.adapters.out.persistence;


import com.brokerx.orderservice.domain.*;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "orders",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"account_id", "client_order_id"})
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class OrderEntity {

    @Id
    private UUID id;

    @Column(name = "client_order_id", nullable = false)
    private UUID clientOrderId;

    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    @Column(name = "symbol", length = 16, nullable = false)
    private String symbol;

    @Enumerated(EnumType.STRING)
    @Column(name = "side", length = 8, nullable = false)
    private Side side;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 8, nullable = false)
    private OrderType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "tif", length = 8, nullable = false)
    private TIF tif;

    @Column(name = "initial_quantity", nullable = false)
    private long initialQuantity;

    @Column(name = "remaining_quantity", nullable = false)
    private long remainingQuantity;

    @Column(name = "limit_price", precision = 18, scale = 2)
    private BigDecimal limitPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public Order toDomain() {
        return new Order(
                id,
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

    public static OrderEntity fromDomain(Order order) {
        OrderEntity entity = new OrderEntity();
        entity.setId(order.getId());
        entity.setClientOrderId(order.getClientOrderId());
        entity.setAccountId(order.getAccountId());
        entity.setSymbol(order.getSymbol());
        entity.setSide(order.getSide());
        entity.setType(order.getType());
        entity.setTif(order.getTif());
        entity.setInitialQuantity(order.getInitialQuantity());
        entity.setRemainingQuantity(order.getRemainingQuantity());
        entity.setLimitPrice(order.getLimitPrice());
        entity.setStatus(order.getStatus());
        entity.setCreatedAt(order.getCreatedAt());
        return entity;
    }
}
