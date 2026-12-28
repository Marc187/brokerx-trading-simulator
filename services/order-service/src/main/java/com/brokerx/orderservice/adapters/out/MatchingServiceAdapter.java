package com.brokerx.orderservice.adapters.out;

import com.brokerx.orderservice.domain.Order;
import com.brokerx.orderservice.ports.in.dto.OrderDTO;
import com.brokerx.orderservice.ports.out.MatchingService;
import java.time.Duration;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class MatchingServiceAdapter implements MatchingService {

  private final WebClient webClient;

  public MatchingServiceAdapter(WebClient webClient) {
    this.webClient = webClient.mutate().baseUrl("http://matching-service:8080").build();
  }

  @Override
  public void enqueueForMatching(Order order) {
    webClient
        .post()
        .uri("/matching")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(OrderDTO.fromDomain(order))
        .retrieve()
        .toBodilessEntity()
        .timeout(Duration.ofSeconds(5))
        .block(Duration.ofSeconds(5));
  }

  @Override
  public boolean cancel(UUID orderId) {
    try {
      webClient
          .delete()
          .uri("/matching/{orderId}", orderId)
          .retrieve()
          .toBodilessEntity()
          .block(Duration.ofSeconds(5));
      return true;
    } catch (
        org.springframework.web.reactive.function.client.WebClientResponseException.Conflict e) {
      return false;
    }
  }
}
