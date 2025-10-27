package com.brokerx.walletservice.adapters.in;

import com.brokerx.walletservice.domain.Position;
import com.brokerx.walletservice.ports.in.PositionService;
import com.brokerx.walletservice.ports.in.dto.PositionDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/positions")
public class PositionController {

    private final PositionService positionService;

    public PositionController(PositionService positionService) {
        this.positionService = positionService;
    }

    @GetMapping("/me")
    public ResponseEntity<?> getPortfolio(@AuthenticationPrincipal Jwt jwt) {
        UUID accountId = UUID.fromString(jwt.getSubject());

        List<Position> positions = positionService.getPositions(accountId);

        List<PositionDTO> positionDTOS = positions.stream()
                .map(PositionDTO::fromDomain)
                .toList();

        return ResponseEntity.ok(positionDTOS);
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<?> getPortfolioForAccount(@PathVariable UUID accountId) {
        List<Position> positions = positionService.getPositions(accountId);

        List<PositionDTO> positionDTOS = positions.stream()
                .map(PositionDTO::fromDomain)
                .toList();

        return ResponseEntity.ok(positionDTOS);
    }

    @GetMapping("/{accountId}/{instrumentSymbol}")
    public ResponseEntity<?> getPortfolioForAccount(@PathVariable UUID accountId,  @PathVariable String instrumentSymbol) {
        return positionService.getPosition(accountId, instrumentSymbol)
                .map(p -> ResponseEntity.ok(PositionDTO.fromDomain(p)))
                .orElseGet(() -> ResponseEntity.ok(PositionDTO.zero(accountId, instrumentSymbol)));
    }
}