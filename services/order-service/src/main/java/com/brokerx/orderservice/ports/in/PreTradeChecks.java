package com.brokerx.orderservice.ports.in;

import com.brokerx.orderservice.ports.in.dto.OrderCommand;

public interface PreTradeChecks {

  void assertValid(OrderCommand cmd);

  class PreTradeException extends RuntimeException {
    public PreTradeException(String message) {
      super(message);
    }
  }
}
