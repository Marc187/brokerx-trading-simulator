package com.brokerx.orderservice.ports.in;

import com.brokerx.orderservice.adapters.in.web.forms.ExecutionReportRequest;
import com.brokerx.orderservice.domain.OrderStatus;
import com.brokerx.orderservice.ports.in.dto.OrderCommand;
import com.brokerx.orderservice.ports.in.dto.OrderDTO;
import com.brokerx.orderservice.ports.in.dto.OrderResponse;
import java.util.List;
import java.util.UUID;

public interface OrderService {

  OrderResponse placeOrder(OrderCommand orderCommand);

  List<OrderDTO> getOrdersForAccountId(UUID accountId);

  void updateOrderStatus(UUID orderId, OrderStatus newStatus);

  void recordExecutionReport(UUID orderId, ExecutionReportRequest report);

  enum Cancellation {
    CANCELED,
    NOT_FOUND,
    CONFLICT
  }

  Cancellation cancel(UUID orderId, UUID accountId);
}
