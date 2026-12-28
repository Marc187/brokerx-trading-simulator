package com.brokerx.matchingservice.adapters.out.persistence.orderworking;

import com.brokerx.matchingservice.domain.OrderWorking;
import com.brokerx.matchingservice.ports.out.OrderWorkingRepository;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class OrderWorkingRepositoryAdapter implements OrderWorkingRepository {

  private final OrderWorkingJpaRepository jpa;

  public OrderWorkingRepositoryAdapter(OrderWorkingJpaRepository jpa) {
    this.jpa = jpa;
  }

  @Override
  public OrderWorking save(OrderWorking orderWorking) {
    return jpa.save(OrderWorkingEntity.fromDomain(orderWorking)).toDomain();
  }

  @Override
  public Optional<OrderWorking> lockBestAskUpToPrice(String symbol, BigDecimal maxPrice) {
    return jpa.lockBestAskUpToPrice(symbol, maxPrice).map(OrderWorkingEntity::toDomain);
  }

  @Override
  public Optional<OrderWorking> lockBestAskAny(String symbol) {
    return jpa.lockBestAskAny(symbol).map(OrderWorkingEntity::toDomain);
  }

  @Override
  public Optional<OrderWorking> lockBestBidDownToPrice(String symbol, BigDecimal minPrice) {
    return jpa.lockBestBidDownToPrice(symbol, minPrice).map(OrderWorkingEntity::toDomain);
  }

  @Override
  public Optional<OrderWorking> lockBestBidAny(String symbol) {
    return jpa.lockBestBidAny(symbol).map(OrderWorkingEntity::toDomain);
  }

  @Override
  public boolean cancelRemaining(UUID orderId, UUID accountId) {
    return jpa.cancelRemaining(orderId, accountId) == 1;
  }
}
