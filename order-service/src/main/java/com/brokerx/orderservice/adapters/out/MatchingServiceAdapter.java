package com.brokerx.orderservice.adapters.out;

import com.brokerx.orderservice.domain.Order;
import com.brokerx.orderservice.ports.in.dto.OrderDTO;
import com.brokerx.orderservice.ports.out.MatchingService;
import java.time.Duration;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class MatchingServiceAdapter implements MatchingService {

  private final WebClient webClient;

  public MatchingServiceAdapter(WebClient webClient) {
    this.webClient = webClient;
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
}
