package com.brokerx.adapters.in.web.forms;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import java.math.BigDecimal;

public record DepositForm(
        @DecimalMin(value = "0.01", inclusive = true, message = "Amount must be positive")
        @Digits(integer = 12, fraction = 2)
        BigDecimal amount
) {}