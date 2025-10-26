package com.brokerx.matchingservice.ports.out;

import com.brokerx.matchingservice.domain.Trade;

public interface TradeRepository {

    Trade save(Trade trade);

}
