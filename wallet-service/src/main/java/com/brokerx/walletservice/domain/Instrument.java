package com.brokerx.walletservice.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Instrument {

    String symbol;
    String name;
    BigDecimal price;
    BigDecimal tickSize;
    BigDecimal bandPercent;
    boolean active;
    Instant createdAt;

}