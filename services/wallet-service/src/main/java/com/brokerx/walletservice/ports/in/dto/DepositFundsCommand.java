package com.brokerx.walletservice.ports.in.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record DepositFundsCommand(UUID accountId, BigDecimal amount) {}
