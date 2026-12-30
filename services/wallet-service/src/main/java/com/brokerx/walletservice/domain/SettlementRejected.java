package com.brokerx.walletservice.domain;

/** A permanent business refusal. Infrastructure failures must be retried separately. */
public class SettlementRejected extends IllegalStateException {
  public SettlementRejected(String message) {
    super(message);
  }
}
