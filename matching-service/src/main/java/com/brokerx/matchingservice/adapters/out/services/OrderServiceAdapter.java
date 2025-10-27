package com.brokerx.matchingservice.adapters.out.services;

import com.brokerx.matchingservice.domain.OrderStatus;
import com.brokerx.matchingservice.ports.out.OrderService;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.util.UUID;

@Component
public class OrderServiceAdapter implements OrderService {

    private final WebClient webClient;

    public OrderServiceAdapter(WebClient webClient) {
        this.webClient = webClient;
    }

    @Override
    public void sendExecutionReport(UUID orderId, UUID tradeId, BigDecimal price, long quantity, long remainingQuantity, OrderStatus newStatus) {
        ExecutionReport report = new ExecutionReport(orderId, tradeId, price, quantity, remainingQuantity, newStatus);

        webClient.post()
                .uri(uri -> uri.path("/orders/{orderId}/execution-reports").build(orderId))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(report)
                .retrieve()
                .toBodilessEntity()
                .subscribe();
    }

    @Override
    public void updateOrderStatus(UUID orderId, OrderStatus newStatus) {
        webClient.patch()
                .uri(uri -> uri.path("/orders/{orderId}/status").build(orderId))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new StatusUpdateRequest(newStatus))
                .retrieve()
                .toBodilessEntity()
                .subscribe();
    }

    public record StatusUpdateRequest(OrderStatus status) {
    }

    public record ExecutionReport(UUID orderId, UUID tradeId, BigDecimal price, long quantity, long remainingQuantity, OrderStatus newStatus) {
    }
}
