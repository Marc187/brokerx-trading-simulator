package com.brokerx.matchingservice.adapters.in.web;

import com.brokerx.matchingservice.ports.in.MatchingService;
import com.brokerx.matchingservice.ports.in.dto.OrderDTO;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/matching")
class MatchingController {

  private final MatchingService matchingService;

  MatchingController(MatchingService matchingService) {
    this.matchingService = matchingService;
  }

  @PostMapping({"", "/"})
  public void accept(@RequestBody OrderDTO order) {
    log.info("[MatchingController] Received request: POST /matching");
    log.info(
        "[MatchingController] Accepting order id={} symbol={} side={} qty={}",
        order.id(),
        order.symbol(),
        order.side(),
        order.initialQuantity());

    matchingService.accept(order);
  }

  @DeleteMapping("/{orderId}")
  public ResponseEntity<Void> cancel(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID orderId) {
    if (!matchingService.cancel(orderId, UUID.fromString(jwt.getSubject())))
      return ResponseEntity.status(409).build();
    return ResponseEntity.noContent().build();
  }
}
