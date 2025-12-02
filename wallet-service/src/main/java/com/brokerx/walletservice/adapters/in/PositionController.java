package com.brokerx.walletservice.adapters.in;

import com.brokerx.walletservice.domain.Position;
import com.brokerx.walletservice.ports.in.PositionService;
import com.brokerx.walletservice.ports.in.dto.PositionDTO;

import java.util.List;
import java.util.UUID;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/wallets/positions")
public class PositionController {

    private final PositionService positionService;

    public PositionController(PositionService positionService) {
        this.positionService = positionService;
    }

    @GetMapping("/me")
    public ResponseEntity<?> getPortfolio(@AuthenticationPrincipal Jwt jwt) {
        log.info("[PositionController] Received request: GET /wallets/positions/me");

        UUID accountId = UUID.fromString(jwt.getSubject());
        log.info("[PositionController] Fetching positions for authenticated accountId={}", accountId);

        List<PositionDTO> positions = positionService.getPositions(accountId);

        return ResponseEntity.ok(positions);
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<?> getPortfolioForAccount(@PathVariable UUID accountId) {
        log.info("[PositionController] Received request: GET /wallets/positions/{}", accountId);
        log.info("[PositionController] Fetching positions for accountId={}", accountId);

        List<PositionDTO> positions = positionService.getPositions(accountId);

        return ResponseEntity.ok(positions);
    }

    @GetMapping("/{accountId}/{instrumentSymbol}")
    public ResponseEntity<PositionDTO> getPortfolioForAccount(
            @PathVariable UUID accountId,
            @PathVariable String instrumentSymbol) {

        log.info("[PositionController] Received request: GET /wallets/positions/{}/{}", accountId, instrumentSymbol);
        log.info("[PositionController] Fetching position for accountId={} instrument={}", accountId, instrumentSymbol);

        return positionService
                .getPosition(accountId, instrumentSymbol)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.info("[PositionController] No position found → returning zero-position for accountId={} instrument={}",
                            accountId, instrumentSymbol);
                    return ResponseEntity.ok(PositionDTO.zero(accountId, instrumentSymbol));
                });
    }
}
