package com.brokerx.adapters.in.web.forms;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class DepositForm {
    @NotNull
    @DecimalMin("10.00")
    private BigDecimal amount;
}
