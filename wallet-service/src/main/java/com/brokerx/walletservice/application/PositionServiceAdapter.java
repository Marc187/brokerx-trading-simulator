package com.brokerx.walletservice.application;

import com.brokerx.walletservice.domain.Position;
import com.brokerx.walletservice.ports.in.PositionService;
import com.brokerx.walletservice.ports.out.PositionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PositionServiceAdapter implements PositionService {

    private final PositionRepository positionRepository;

    public PositionServiceAdapter(PositionRepository positionRepository) {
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
