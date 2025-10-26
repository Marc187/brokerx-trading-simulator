package com.brokerx.orderservice.adapters.out;

import com.brokerx.orderservice.ports.in.dto.InstrumentDTO;
import com.brokerx.orderservice.ports.in.dto.PositionDTO;
import com.brokerx.orderservice.ports.out.WalletServicePort;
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

    public WalletServiceAdapter() {
        this.webClient = WebClient.builder()
                .baseUrl("http://api-gateway:8080/api/v1/")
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
    public BigDecimal getBalance(UUID accountId) {
        return webClient.get()
                .uri(uri -> uri.path("/wallets/{accountId}").build(accountId))
                .retrieve()
                .bodyToMono(BalanceResponse.class)
                .map(BalanceResponse::balance)
                .block();
    }

    @Override
    public InstrumentDTO getInstrumentBySymbol(String symbol) {
        return webClient.get()
                .uri(uri -> uri.path("/instruments/{symbol}").build(symbol))
                .retrieve()
                .bodyToMono(InstrumentDTO.class)
                .block();
    }

    @Override
    public PositionDTO getPosition(UUID accountId, String instrumentSymbol) {
        return webClient.get()
                .uri(uri -> uri.path("/positions/{accountId}/{instrumentSymbol}").build(accountId, instrumentSymbol))
                .retrieve()
                .bodyToMono(PositionDTO.class)
                .block();
    }

    // DTO
    record BalanceResponse(UUID id, BigDecimal balance) {
    }
}