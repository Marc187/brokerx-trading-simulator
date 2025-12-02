package com.brokerx.walletservice.application;

import com.brokerx.walletservice.domain.Position;
import com.brokerx.walletservice.ports.in.PositionService;
import com.brokerx.walletservice.ports.in.dto.PositionDTO;
import com.brokerx.walletservice.ports.out.PositionRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

@Service
public class PositionServiceAdapter implements PositionService {

    private final PositionRepository positionRepository;

    public PositionServiceAdapter(PositionRepository positionRepository) {
        this.positionRepository = positionRepository;
    }

    @Override
    public List<PositionDTO> getPositions(UUID accountId) {
        List<Position> positions = positionRepository.findPositionsByAccountId(accountId);
        return positions.stream().map(PositionDTO::fromDomain).toList();
    }

    @Override
    public Optional<PositionDTO> getPosition(UUID accountId, String symbol) {
        Optional<Position> position = positionRepository.findPositionByAccountIdAndSymbol(accountId, symbol);
        return position.map(PositionDTO::fromDomain);
    }
}
