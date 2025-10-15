package com.brokerx.ports.in;

import com.brokerx.ports.in.dto.DepositFundsCommand;

import java.math.BigDecimal;

public interface DepositFunds {
    BigDecimal deposit(DepositFundsCommand cmd);
}