package com.brokerx.orderservice.adapters.out;

import com.brokerx.orderservice.ports.out.WalletServicePort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.BearerTokenAuthentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.util.UUID;

@Component
public class WalletServiceAdapter implements WalletServicePort {

    private final WebClient webClient;

    public WalletServiceAdapter(
            @Value("${app.api-gateway-url}") String apiGatewayUrl,
            WebClient.Builder builder) {
        this.webClient = builder
                .baseUrl(apiGatewayUrl)
                .filter(bearerFromSecurityContext())
                .build();
    }

    private ExchangeFilterFunction bearerFromSecurityContext() {
        return (request, next) -> {
            String token = currentJwtTokenValue();
            if (token == null || token.isBlank()) {
                return next.exchange(request);
            }
            ClientRequest withAuth = ClientRequest.from(request)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .build();
            return next.exchange(withAuth);
        };
    }

    private String currentJwtTokenValue() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            return jwtAuth.getToken().getTokenValue();
        }
        if (auth instanceof BearerTokenAuthentication bearer) {
            return bearer.getToken().getTokenValue();
        }
        return null;
    }

    @Override
    public void ensureWallet(UUID accountId) {
        webClient.post()
                .uri(uri -> uri.path("/wallet/accounts/{id}/ensure").build(accountId))
                .retrieve()
                .toBodilessEntity()
                .block();
    }

    @Override
    public BigDecimal getBalance(UUID accountId) {
        return webClient.get()
                .uri(uri -> uri.path("/wallet/accounts/{id}/balance").build(accountId))
                .retrieve()
                .bodyToMono(BalanceResponse.class)
                .map(BalanceResponse::balance)
                .block();
    }

    // DTO
    record BalanceResponse(BigDecimal balance) { }
}