package com.brokerx.matchingservice.adapters.out.persistence.orderworking;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderWorkingJpaRepository extends JpaRepository<OrderWorkingEntity, UUID> {

  // Best ASK (lowest price, oldest) up to a max price (LIMIT BUY)
  @Query(
      value =
          """
      SELECT * FROM orders_working
      WHERE symbol = :symbol
        AND side = 'SELL'
        AND status = 'WORKING'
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
        AND status = 'WORKING'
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
        AND status = 'WORKING'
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
        AND status = 'WORKING'
      ORDER BY limit_price DESC, created_at ASC
      LIMIT 1
      FOR UPDATE SKIP LOCKED
      """,
      nativeQuery = true)
  Optional<OrderWorkingEntity> lockBestBidAny(@Param("symbol") String symbol);

  //    // Decrement leaves; set FILLED if reaches 0, else PARTIALLY_FILLED/WORKING
  //    @Modifying
  //    @Query(value = """
  //      UPDATE order_book_working
  //         SET leaves_qty = GREATEST(leaves_qty - :delta, 0),
  //             status = CASE
  //                        WHEN leaves_qty - :delta <= 0 THEN 'FILLED'
  //                        WHEN initial_qty - (leaves_qty - :delta) > 0 THEN 'PARTIALLY_FILLED'
  //                        ELSE 'WORKING'
  //                      END,
  //             updated_at = now()
  //       WHERE id = :orderId
  //      """, nativeQuery = true)
  //    int applyFill(@Param("orderId") UUID orderId, @Param("delta") long delta);

}
