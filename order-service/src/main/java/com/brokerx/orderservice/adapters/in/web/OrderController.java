package com.brokerx.orderservice.adapters.in.web;

import com.brokerx.orderservice.adapters.in.web.forms.ExecutionReportRequest;
import com.brokerx.orderservice.adapters.in.web.forms.OrderForm;
import com.brokerx.orderservice.adapters.in.web.forms.StatusUpdateRequest;
import com.brokerx.orderservice.ports.in.OrderUseCase;
import com.brokerx.orderservice.ports.in.dto.OrderCommand;
import com.brokerx.orderservice.ports.in.dto.OrderDTO;
import com.brokerx.orderservice.ports.in.dto.OrderResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Controller
public class OrderController {

    private final OrderUseCase orderService;

    public OrderController(OrderUseCase orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/me")
    public ResponseEntity<?> getAll(@AuthenticationPrincipal Jwt jwt) {
        UUID accountId = UUID.fromString(jwt.getSubject());

        List<OrderDTO> orders = orderService.getOrdersForAccountId(accountId);

        return ResponseEntity.ok(orders);
    }

    @PostMapping
    public ResponseEntity<?> createOrder(@AuthenticationPrincipal Jwt jwt,
                                         @RequestBody @Valid OrderForm orderForm) {

        UUID accountId = UUID.fromString(jwt.getSubject());

        OrderCommand orderCommand = new OrderCommand(
                accountId,
                orderForm.getClientOrderId(),
                orderForm.getSymbol(),
                orderForm.getSide(),
                orderForm.getType(),
                orderForm.getTif(),
                orderForm.getQuantity(),
                orderForm.getLimitPrice()
        );

        OrderResponse orderResponse =  orderService.placeOrder(orderCommand);

        return ResponseEntity.ok(orderResponse);
    }


    @PatchMapping("/{orderId}/status")
    public ResponseEntity<?> updateStatus(@PathVariable UUID orderId,
                                          @RequestBody StatusUpdateRequest request) {
        orderService.updateOrderStatus(orderId, request.status());

        return ResponseEntity.ok().build();
    }

    @PostMapping("/orders/{orderId}/execution-reports")
    public ResponseEntity<Void> recordExecution(
            @PathVariable UUID orderId,
            @Valid @RequestBody ExecutionReportRequest req) {
        orderService.recordExecutionReport(orderId, req);
        return ResponseEntity.ok().build();
    }
}