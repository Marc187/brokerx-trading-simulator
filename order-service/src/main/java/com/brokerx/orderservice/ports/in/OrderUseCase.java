package com.brokerx.orderservice.ports.in;

import com.brokerx.orderservice.ports.in.dto.OrderCommand;
import com.brokerx.orderservice.ports.in.dto.OrderDTO;
import com.brokerx.orderservice.ports.in.dto.OrderResponse;

import java.util.List;
import java.util.UUID;

public interface OrderUseCase {

    OrderResponse placeOrder(OrderCommand orderCommand);

    List<OrderDTO> getOrdersForAccountId(UUID accountId);

}
