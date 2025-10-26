package com.brokerx.walletservice.ports.in;

import com.brokerx.walletservice.domain.Position;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PositionUseCase {

    List<Position> getPositions(UUID accountId);

    Optional<Position> getPosition(UUID accountId, String symbol);

}
