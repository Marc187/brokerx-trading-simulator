package com.brokerx.matchingservice.adapters.out.services;

import com.brokerx.matchingservice.domain.Trade;
import com.brokerx.matchingservice.ports.in.dto.ApplyFillRequest;
import com.brokerx.matchingservice.ports.out.WalletService;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class WalletServiceAdapter implements WalletService {

  private final WebClient webClient;

  public WalletServiceAdapter(WebClient webClient) {
    this.webClient = webClient.mutate().baseUrl("http://wallet-service:8080").build();
  }

  @Override
  public void applyFill(Trade trade, UUID buyerAccountId, UUID sellerAccountId) {
    ApplyFillRequest applyFillRequest =
        new ApplyFillRequest(
            trade.getId(),
            trade.getSymbol(),
            trade.getPrice(),
            trade.getQuantity(),
            buyerAccountId,
            sellerAccountId,
            trade.getTradedAt());

    webClient
        .post()
        .uri(uriBuilder -> uriBuilder.path("/wallets/fill").build())
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(applyFillRequest)
        .retrieve()
        .toBodilessEntity()
        .block(java.time.Duration.ofSeconds(5));
  }
}
