package com.brokerx.matchingservice.adapters.out.persistence.orderworking;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface OrderWorkingJpaRepository extends JpaRepository<OrderWorkingEntity, UUID> {

  // Best ASK (lowest price, oldest) up to a max price (LIMIT BUY)
  @Query(
      value =
          """
      SELECT * FROM orders_working
      WHERE symbol = :symbol
        AND side = 'SELL'
        AND status IN ('WORKING', 'PARTIALLY_FILLED')
        AND remaining_quantity > 0
        AND limit_price <= :maxPrice
      ORDER BY limit_price ASC, created_at ASC
      LIMIT 1
      FOR UPDATE SKIP LOCKED
      """,
      nativeQuery = true)
  Optional<OrderWorkingEntity> lockBestAskUpToPrice(
      @Param("symbol") String symbol, @Param("maxPrice") BigDecimal maxPrice);

  // Best ASK (for MARKET BUY)
  @Query(
      value =
          """
      SELECT * FROM orders_working
      WHERE symbol = :symbol
        AND side = 'SELL'
        AND status IN ('WORKING', 'PARTIALLY_FILLED')
        AND remaining_quantity > 0
      ORDER BY limit_price ASC, created_at ASC
      LIMIT 1
      FOR UPDATE SKIP LOCKED
      """,
      nativeQuery = true)
  Optional<OrderWorkingEntity> lockBestAskAny(@Param("symbol") String symbol);

  // Best BID (highest price, oldest) down to a min price (LIMIT SELL)
  @Query(
      value =
          """
      SELECT * FROM orders_working
      WHERE symbol = :symbol
        AND side = 'BUY'
        AND status IN ('WORKING', 'PARTIALLY_FILLED')
        AND remaining_quantity > 0
        AND limit_price >= :minPrice
      ORDER BY limit_price DESC, created_at ASC
      LIMIT 1
      FOR UPDATE SKIP LOCKED
      """,
      nativeQuery = true)
  Optional<OrderWorkingEntity> lockBestBidDownToPrice(
      @Param("symbol") String symbol, @Param("minPrice") BigDecimal minPrice);

  // Best BID (for MARKET SELL)
  @Query(
      value =
          """
      SELECT * FROM orders_working
      WHERE symbol = :symbol
        AND side = 'BUY'
        AND status IN ('WORKING', 'PARTIALLY_FILLED')
        AND remaining_quantity > 0
      ORDER BY limit_price DESC, created_at ASC
      LIMIT 1
      FOR UPDATE SKIP LOCKED
      """,
      nativeQuery = true)
  Optional<OrderWorkingEntity> lockBestBidAny(@Param("symbol") String symbol);

  // PostgreSQL waits for concurrent fills and rechecks this predicate against the committed row.
  @Transactional
  @Modifying(clearAutomatically = true, flushAutomatically = true)
  @Query(
      value =
          "UPDATE orders_working SET status = 'CANCELED' WHERE order_id = ?1 AND account_id = ?2 "
              + "AND remaining_quantity > 0 AND status IN ('WORKING', 'PARTIALLY_FILLED', 'CANCELED')",
      nativeQuery = true)
  int cancelRemaining(UUID orderId, UUID accountId);
}
