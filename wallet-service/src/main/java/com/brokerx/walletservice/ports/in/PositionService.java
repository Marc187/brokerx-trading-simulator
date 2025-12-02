package com.brokerx.walletservice.ports.in;

import com.brokerx.walletservice.domain.Position;
import com.brokerx.walletservice.ports.in.dto.PositionDTO;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PositionService {

  List<PositionDTO> getPositions(UUID accountId);

  Optional<PositionDTO> getPosition(UUID accountId, String symbol);
}
