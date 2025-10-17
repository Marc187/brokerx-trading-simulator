package com.brokerx.ports.in;

import com.brokerx.domain.account.Wallet;
import com.brokerx.ports.in.dto.DepositFundsCommand;

import java.math.BigDecimal;
import java.util.UUID;

public interface WalletUseCase {
    BigDecimal deposit(DepositFundsCommand cmd);

    Wallet getWalletByAccountId(UUID accountId);
}