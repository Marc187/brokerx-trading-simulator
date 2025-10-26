package com.brokerx.orderservice.adapters.out;

import com.brokerx.orderservice.ports.in.dto.InstrumentDTO;
import com.brokerx.orderservice.ports.in.dto.PositionDTO;
import com.brokerx.orderservice.ports.out.WalletService;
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