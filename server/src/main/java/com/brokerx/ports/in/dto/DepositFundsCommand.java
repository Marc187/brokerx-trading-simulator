package com.brokerx.ports.in.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record DepositFundsCommand(UUID accountId, BigDecimal amount) {}