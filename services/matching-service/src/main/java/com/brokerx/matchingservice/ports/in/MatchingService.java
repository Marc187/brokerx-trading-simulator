package com.brokerx.matchingservice.ports.in;

import com.brokerx.matchingservice.ports.in.dto.OrderDTO;
import java.util.UUID;

public interface MatchingService {

  void accept(OrderDTO orderDTO);

  boolean cancel(UUID orderId, UUID accountId);
}
