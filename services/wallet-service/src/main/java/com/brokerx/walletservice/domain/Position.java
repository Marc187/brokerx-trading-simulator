package com.brokerx.walletservice.domain;

import java.math.BigInteger;
import java.time.Instant;
import java.util.UUID;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Position {

  private UUID id;
  private UUID accountId;
  private String symbol;
  private BigInteger quantity;
  private Instant updatedAt;
}
