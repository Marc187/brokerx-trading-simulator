package com.brokerx.orderservice.adapters.in.web;

import com.brokerx.orderservice.adapters.in.web.forms.ExecutionReportRequest;
import com.brokerx.orderservice.adapters.in.web.forms.OrderForm;
import com.brokerx.orderservice.adapters.in.web.forms.StatusUpdateRequest;
import com.brokerx.orderservice.application.OrderServiceAdapter.MatchingOutcomeUnknown;
import com.brokerx.orderservice.ports.in.OrderService;
import com.brokerx.orderservice.ports.in.dto.OrderCommand;
import com.brokerx.orderservice.ports.in.dto.OrderDTO;
import com.brokerx.orderservice.ports.in.dto.OrderResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/orders")
public class OrderController {

  private final OrderService orderService;

  public OrderController(OrderService orderService) {
    this.orderService = orderService;
  }

  @ExceptionHandler(MatchingOutcomeUnknown.class)
  ResponseEntity<?> unknownOutcome(MatchingOutcomeUnknown ex) {
    log.warn("Matching outcome unknown for order {}", ex.orderId);
    return ResponseEntity.status(502)
        .body(Map.of("orderId", ex.orderId, "reason", ex.getMessage()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ResponseEntity<?> invalidOrder(MethodArgumentNotValidException ex) {
    var field = ex.getBindingResult().getFieldError();
    String reason =
        field == null ? "Invalid order." : field.getField() + ": " + field.getDefaultMessage();
    return ResponseEntity.badRequest().body(Map.of("reason", reason));
  }

  @GetMapping("/me")
  public ResponseEntity<?> getAll(@AuthenticationPrincipal Jwt jwt) {
    log.info("[OrderController] Received request: GET /orders/me");

    UUID accountId = UUID.fromString(jwt.getSubject());
    log.info("[OrderController] Fetching orders for authenticated accountId={}", accountId);

    List<OrderDTO> orders = orderService.getOrdersForAccountId(accountId);

    return ResponseEntity.ok(orders);
  }

  @PostMapping({"", "/"})
  public ResponseEntity<?> createOrder(
      @AuthenticationPrincipal Jwt jwt, @RequestBody @Valid OrderForm orderForm) {

    log.info("[OrderController] Received request: POST /orders");

    UUID accountId = UUID.fromString(jwt.getSubject());
    log.info(
        "[OrderController] Creating new order for accountId={} symbol={} side={} qty={}",
        accountId,
        orderForm.getSymbol(),
        orderForm.getSide(),
        orderForm.getQuantity());

    OrderCommand orderCommand =
        new OrderCommand(
            accountId,
            orderForm.getClientOrderId(),
            orderForm.getSymbol(),
            orderForm.getSide(),
            orderForm.getType(),
            orderForm.getTif(),
            orderForm.getQuantity(),
            orderForm.getLimitPrice());

    OrderResponse orderResponse = orderService.placeOrder(orderCommand);

    log.info(
        "[OrderController] Order created: accountId={} orderId={}",
        accountId,
        orderResponse.orderId());

    return ResponseEntity.ok(orderResponse);
  }

  @PatchMapping("/{orderId}/status")
  public ResponseEntity<?> updateStatus(
      @PathVariable UUID orderId, @RequestBody StatusUpdateRequest request) {

    log.info("[OrderController] Received request: PATCH /orders/{}/status", orderId);
    log.info(
        "[OrderController] Updating order status: orderId={} newStatus={}",
        orderId,
        request.status());

    orderService.updateOrderStatus(orderId, request.status());

    return ResponseEntity.ok().build();
  }

  @PostMapping("/{orderId}/execution-reports")
  public ResponseEntity<Void> recordExecution(
      @PathVariable UUID orderId, @Valid @RequestBody ExecutionReportRequest req) {

    log.info("[OrderController] Received request: POST /orders/{}/execution-reports", orderId);
    log.info(
        "[OrderController] Recording execution report: orderId={} execId={} qtyFilled={} price={}",
        orderId,
        req.tradeId(),
        req.quantity(),
        req.price());

    orderService.recordExecutionReport(orderId, req);
    return ResponseEntity.ok().build();
  }

  @DeleteMapping("/{orderId}")
  public ResponseEntity<?> cancel(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID orderId) {
    return switch (orderService.cancel(orderId, UUID.fromString(jwt.getSubject()))) {
      case CANCELED -> ResponseEntity.noContent().build();
      case NOT_FOUND -> ResponseEntity.status(404).body(Map.of("reason", "Order not found."));
      case CONFLICT ->
          ResponseEntity.status(409)
              .body(
                  Map.of(
                      "reason", "Order is not resting. Refresh your orders and check its status."));
    };
  }
}
