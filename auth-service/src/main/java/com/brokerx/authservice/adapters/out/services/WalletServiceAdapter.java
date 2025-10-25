package com.brokerx.authservice.adapters.out.services;

import com.brokerx.authservice.ports.out.TokenProvider;
import com.brokerx.authservice.ports.out.WalletServicePort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;
import java.util.UUID;

@Component
public class WalletServiceAdapter implements WalletServicePort {

    private final WebClient webClient;
    private final TokenProvider tokenProvider;

    public WalletServiceAdapter(WebClient walletWebClient, TokenProvider tokenProvider) {
        this.webClient = walletWebClient;
        this.tokenProvider = tokenProvider;
    }

    @Override
    public void createWalletForAccount(UUID accountId) {
        String token = tokenProvider.issue("auth-service", Map.of());

        webClient.post()
                .uri(uriBuilder -> uriBuilder.path("/wallets").queryParam("accountId", accountId).build())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .retrieve()
                .toBodilessEntity()
                .block();
    }
}