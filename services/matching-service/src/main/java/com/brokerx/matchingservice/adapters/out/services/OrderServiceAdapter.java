package com.brokerx.matchingservice.adapters.out.services;

import com.brokerx.matchingservice.domain.OrderStatus;
import com.brokerx.matchingservice.ports.out.OrderService;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class OrderServiceAdapter implements OrderService {

  private final WebClient webClient;

  public OrderServiceAdapter(WebClient webClient) {
    this.webClient = webClient.mutate().baseUrl("http://order-service:8080").build();
  }

  @Override
  public void sendExecutionReport(
      UUID orderId,
      UUID tradeId,
      BigDecimal price,
      long quantity,
      long remainingQuantity,
      OrderStatus newStatus) {
    ExecutionReport report =
        new ExecutionReport(orderId, tradeId, price, quantity, remainingQuantity, newStatus);

    webClient
        .post()
        .uri(uri -> uri.path("/orders/{orderId}/execution-reports").build(orderId))
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(report)
        .retrieve()
        .toBodilessEntity()
        .timeout(Duration.ofSeconds(5))
        .block(Duration.ofSeconds(5));
  }

  @Override
  public void updateOrderStatus(UUID orderId, OrderStatus newStatus) {
    webClient
        .patch()
        .uri(uri -> uri.path("/orders/{orderId}/status").build(orderId))
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(new StatusUpdateRequest(newStatus))
        .retrieve()
        .toBodilessEntity()
        .timeout(Duration.ofSeconds(5))
        .block(Duration.ofSeconds(5));
  }

  public record StatusUpdateRequest(OrderStatus status) {}

  public record ExecutionReport(
      UUID orderId,
      UUID tradeId,
      BigDecimal price,
      long quantity,
      long remainingQuantity,
      OrderStatus newStatus) {}
}
