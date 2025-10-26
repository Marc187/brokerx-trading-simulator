package com.brokerx.walletservice.adapters.out.persistence.position;

import com.brokerx.walletservice.domain.Position;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigInteger;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "positions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PositionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    @Column(name = "symbol", nullable = false, length = 16)
    private String symbol;

    @Column(name = "quantity", nullable = false)
    private BigInteger quantity = BigInteger.ZERO;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @PrePersist
    @PreUpdate
    public void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public static PositionEntity fromDomain(Position position) {
        if (position == null) return null;

        return PositionEntity.builder()
                .id(position.getId())
                .accountId(position.getAccountId())
                .symbol(position.getSymbol())
                .quantity(position.getQuantity())
                .updatedAt(position.getUpdatedAt())
                .build();
    }

    public Position toDomain() {
        return Position.builder()
                .id(this.id)
                .accountId(this.accountId)
                .symbol(this.symbol)
                .quantity(this.quantity)
                .updatedAt(this.updatedAt)
                .build();
    }
}