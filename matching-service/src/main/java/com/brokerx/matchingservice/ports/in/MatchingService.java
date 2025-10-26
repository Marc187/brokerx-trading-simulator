package com.brokerx.matchingservice.ports.in;

import com.brokerx.matchingservice.ports.in.dto.OrderDTO;

public interface MatchingService {

    void accept(OrderDTO orderDTO);

}
