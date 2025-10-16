package com.brokerx.ports.in.dto;

import java.math.BigDecimal;

public record DepositResponse(BigDecimal newBalance) {}