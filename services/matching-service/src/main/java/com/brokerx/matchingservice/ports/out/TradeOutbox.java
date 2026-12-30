package com.brokerx.matchingservice.ports.out;

import com.brokerx.matchingservice.domain.TradeEvent;

public interface TradeOutbox {
  void append(TradeEvent event);
}
