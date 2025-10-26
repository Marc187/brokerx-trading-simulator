package com.brokerx.walletservice.ports.out;

import com.brokerx.walletservice.domain.Position;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PositionRepository {

    List<Position> getPositionsByAccountId(UUID accountId);

    Optional<Position> getPositionByAccountIdAndSymbol(UUID accountId, String symbol);

}
