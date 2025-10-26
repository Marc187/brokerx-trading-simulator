package com.brokerx.matchingservice.ports.out;

import com.brokerx.matchingservice.domain.Trade;

import java.math.BigDecimal;
import java.util.UUID;

public interface WalletService {
    void applyFill(Trade trade, UUID buyerAccountId, UUID sellerAccountId);
}
