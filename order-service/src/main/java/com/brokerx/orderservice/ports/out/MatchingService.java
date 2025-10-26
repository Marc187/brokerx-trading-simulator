package com.brokerx.orderservice.ports.out;

import com.brokerx.orderservice.domain.Order;

public interface MatchingService {

    void enqueueForMatching(Order order);

}
