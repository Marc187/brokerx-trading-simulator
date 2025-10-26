package com.brokerx.orderservice.adapters.out.persistence;

import com.brokerx.orderservice.domain.Instrument;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "instruments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class InstrumentEntity {

    @Id
    @Column(length = 16, nullable = false, unique = true)
    private String symbol;

    @Column(length = 64, nullable = false)
    private String name;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal price;

    @Column(name = "tick_size", nullable = false, precision = 10, scale = 4)
    private BigDecimal tickSize = BigDecimal.valueOf(0.01);

    @Column(name = "band_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal bandPercent = BigDecimal.valueOf(10.00);

    @Column(nullable = false)
    private boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public Instrument toDomain() {
        return new Instrument(
                symbol,
                name,
                price,
                tickSize,
                bandPercent,
                active,
                createdAt
        );
    }

    public static InstrumentEntity fromDomain(Instrument instrument) {
        InstrumentEntity entity = new InstrumentEntity();
        entity.setSymbol(instrument.getSymbol());
        entity.setName(instrument.getName());
        entity.setPrice(instrument.getPrice());
        entity.setTickSize(instrument.getTickSize());
        entity.setBandPercent(instrument.getBandPercent());
        entity.setActive(instrument.isActive());
        entity.setCreatedAt(instrument.getCreatedAt());
        return entity;
    }
}
