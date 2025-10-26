package com.brokerx.walletservice.adapters.in.web.forms;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ApplyFillForm(
        UUID tradeId,
        String symbol,
        BigDecimal price,
        long quantity,
        UUID buyerAccountId,
        UUID sellerAccountId,
        Instant tradedAt
) {
}
