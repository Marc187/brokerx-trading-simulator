package com.brokerx.matchingservice.ports.out;

import com.brokerx.matchingservice.domain.OrderWorking;

import java.math.BigDecimal;
import java.util.Optional;

public interface OrderWorkingRepository {

    OrderWorking save(OrderWorking orderWorking);

    // Best ASK (lowest price, oldest) up to a max price (LIMIT BUY)
    Optional<OrderWorking> lockBestAskUpToPrice(String symbol,
                                                                 BigDecimal maxPrice);

    // Best ASK (for MARKET BUY)
    Optional<OrderWorking> lockBestAskAny(String symbol);

    // Best BID (highest price, oldest) down to a min price (LIMIT SELL)
    Optional<OrderWorking> lockBestBidDownToPrice(String symbol,
                                                        BigDecimal minPrice);

    // Best BID (for MARKET SELL)
    Optional<OrderWorking> lockBestBidAny(String symbol);

}
