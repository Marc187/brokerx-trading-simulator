package com.brokerx.orderservice.adapters.out.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderJpaRepository extends JpaRepository<OrderEntity, UUID> {

  Optional<OrderEntity> findByAccountIdAndClientOrderId(UUID accountId, UUID clientOrderId);

  List<OrderEntity> findAllByAccountId(UUID accountId);
}
