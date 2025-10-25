package com.brokerx.walletservice.adapters.in.web.forms;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record DepositForm(
        @NotNull(message = "Amount is required")
        @DecimalMin(value = "10.00", message = "Amount must be >= 10.00")
        @Digits(integer = 12, fraction = 2, message = "Amount must have at most 2 decimals")
        BigDecimal amount
) {}