package com.brokerx.orderservice.adapters.out.persistence;

import com.brokerx.orderservice.domain.Order;
import com.brokerx.orderservice.ports.out.OrderRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

@Repository
public class OrderRepositoryAdapter implements OrderRepository {

  private final OrderJpaRepository jpa;

  public OrderRepositoryAdapter(OrderJpaRepository jpa) {
    this.jpa = jpa;
  }

  @Override
  public Optional<Order> findByAccountIdAndClientOrderId(UUID accountId, UUID clientOrderId) {
    return jpa.findByAccountIdAndClientOrderId(accountId, clientOrderId).map(OrderEntity::toDomain);
  }

  @Override
  public Optional<Order> findById(UUID orderId) {
    return jpa.findById(orderId).map(OrderEntity::toDomain);
  }

  @Override
  public List<Order> findByAccountId(UUID accountId) {
    return jpa.findAllByAccountId(accountId).stream()
        .map(OrderEntity::toDomain)
        .collect(Collectors.toList());
  }

  @Override
  public Order save(Order order) {
    jpa.save(OrderEntity.fromDomain(order));
    return order;
  }

  @Override
  public boolean cancelRemaining(UUID orderId, UUID accountId) {
    return jpa.cancelRemaining(orderId, accountId) == 1;
  }

  @Override
  public Optional<Order> lockById(UUID orderId) {
    return jpa.lockById(orderId).map(OrderEntity::toDomain);
  }
}
