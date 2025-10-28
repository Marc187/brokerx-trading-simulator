package com.brokerx.matchingservice.ports.out;

import com.brokerx.matchingservice.domain.OrderStatus;
import java.math.BigDecimal;
import java.util.UUID;

public interface OrderService {

  void sendExecutionReport(
      UUID orderId,
      UUID tradeId,
      BigDecimal price,
      long quantity,
      long remainingQuantity,
      OrderStatus newStatus);

  void updateOrderStatus(UUID orderId, OrderStatus newStatus);
}
