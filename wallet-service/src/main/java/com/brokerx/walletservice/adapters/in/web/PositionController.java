package com.brokerx.walletservice.adapters.in.web;

import com.brokerx.walletservice.domain.Position;
import com.brokerx.walletservice.ports.in.PositionUseCase;
import com.brokerx.walletservice.ports.in.dto.PositionDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.UUID;

@Controller
public class PositionController {

    private final PositionUseCase positionService;

    public PositionController(PositionUseCase positionService) {
        this.positionService = positionService;
    }

    @GetMapping("/positions/me")
    public ResponseEntity<?> getPortfolio(@AuthenticationPrincipal Jwt jwt) {
        UUID accountId = UUID.fromString(jwt.getSubject());

        List<Position> positions = positionService.getPositions(accountId);

        List<PositionDTO> positionDTOS = positions.stream()
                .map(PositionDTO::fromDomain)
                .toList();

        return ResponseEntity.ok(positionDTOS);
    }

    @GetMapping("/positions/{accountId}")
    public ResponseEntity<?> getPortfolioForAccount(@PathVariable UUID accountId) {
        List<Position> positions = positionService.getPositions(accountId);

        List<PositionDTO> positionDTOS = positions.stream()
                .map(PositionDTO::fromDomain)
                .toList();

        return ResponseEntity.ok(positionDTOS);
    }

    @GetMapping("/positions/{accountId}/{instrumentSymbol}")
    public ResponseEntity<?> getPortfolioForAccount(@PathVariable UUID accountId,  @PathVariable String instrumentSymbol) {
        return positionService.getPosition(accountId, instrumentSymbol)
                .map(p -> ResponseEntity.ok(PositionDTO.fromDomain(p)))
                .orElseGet(() -> ResponseEntity.ok(PositionDTO.zero(accountId, instrumentSymbol)));
    }
}