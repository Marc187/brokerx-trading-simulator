package com.brokerx.orderservice.adapters.out.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface OrderJpaRepository extends JpaRepository<OrderEntity, UUID> {

  Optional<OrderEntity> findByAccountIdAndClientOrderId(UUID accountId, UUID clientOrderId);

  List<OrderEntity> findAllByAccountId(UUID accountId);

  // PostgreSQL waits for concurrent fills and rechecks this predicate against the committed row.
  @Transactional
  @Modifying(clearAutomatically = true, flushAutomatically = true)
  @Query(
      value =
          "UPDATE orders SET status = 'CANCELED' WHERE id = ?1 AND account_id = ?2 "
              + "AND remaining_quantity > 0 AND status IN ('WORKING', 'PARTIALLY_FILLED', 'CANCELED')",
      nativeQuery = true)
  int cancelRemaining(UUID orderId, UUID accountId);

  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT o FROM OrderEntity o WHERE o.id = ?1")
  Optional<OrderEntity> lockById(UUID orderId);
}
