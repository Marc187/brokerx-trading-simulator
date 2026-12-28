package com.brokerx.walletservice.domain;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
