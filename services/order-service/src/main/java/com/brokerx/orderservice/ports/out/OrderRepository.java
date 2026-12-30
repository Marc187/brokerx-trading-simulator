package com.brokerx.orderservice.ports.out;

import com.brokerx.orderservice.domain.Order;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {

  Optional<Order> findByAccountIdAndClientOrderId(UUID accountId, UUID clientOrderId);

  Optional<Order> findById(UUID orderId);

  List<Order> findByAccountId(UUID accountId);

  boolean insertIfAbsent(Order order);

  Order save(Order o);

  boolean cancelRemaining(UUID orderId, UUID accountId);

  Optional<Order> lockById(UUID orderId);
}
