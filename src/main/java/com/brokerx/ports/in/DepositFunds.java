package com.brokerx.ports.in;

import java.math.BigDecimal;

public interface DepositFunds {
    BigDecimal deposit(DepositFundsCommand cmd);
}