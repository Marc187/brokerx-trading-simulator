package com.brokerx.walletservice.ports.out;

import com.brokerx.walletservice.domain.Position;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PositionRepository {

    List<Position> findPositionsByAccountId(UUID accountId);

    Optional<Position> findPositionByAccountIdAndSymbol(UUID accountId, String symbol);

    Position save(Position position);
}
