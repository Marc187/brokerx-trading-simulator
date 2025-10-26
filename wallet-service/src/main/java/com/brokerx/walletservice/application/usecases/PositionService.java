package com.brokerx.walletservice.application.usecases;

import com.brokerx.walletservice.domain.Position;
import com.brokerx.walletservice.ports.in.PositionUseCase;
import com.brokerx.walletservice.ports.out.PositionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PositionService implements PositionUseCase {

    private final PositionRepository positionRepository;

    public PositionService(PositionRepository positionRepository) {
        this.positionRepository = positionRepository;
    }

    @Override
    public List<Position> getPositions(UUID accountId) {
        return positionRepository.findPositionsByAccountId(accountId);
    }

    @Override
    public Optional<Position> getPosition(UUID accountId, String symbol) {
        return positionRepository.findPositionByAccountIdAndSymbol(accountId, symbol);
    }
}
