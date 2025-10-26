package com.brokerx.matchingservice.adapters.out;

import com.brokerx.matchingservice.domain.Trade;
import com.brokerx.matchingservice.ports.in.dto.ApplyFillRequest;
import com.brokerx.matchingservice.ports.out.WalletService;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.util.UUID;

@Component
public class WalletServiceAdapter implements WalletService {

    private final WebClient webClient;

    public WalletServiceAdapter(WebClient webClient) {
        this.webClient = webClient;
    }

    @Override
    public void applyFill(Trade trade, UUID buyerAccountId, UUID sellerAccountId) {
        ApplyFillRequest applyFillRequest = new ApplyFillRequest(
                trade.getId(),
                trade.getSymbol(),
                trade.getPrice(),
                trade.getQuantity(),
                buyerAccountId,
                sellerAccountId,
                trade.getTradedAt()
        );

        webClient.post()
                .uri(uriBuilder -> uriBuilder.path("/wallets/fill").build())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(applyFillRequest)
                .retrieve()
                .toBodilessEntity()
                .subscribe();
    }
}
