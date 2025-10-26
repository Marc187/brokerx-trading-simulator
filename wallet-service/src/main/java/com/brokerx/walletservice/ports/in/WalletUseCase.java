package com.brokerx.walletservice.ports.in;

import com.brokerx.walletservice.adapters.in.web.forms.ApplyFillForm;
import com.brokerx.walletservice.domain.Wallet;
import com.brokerx.walletservice.ports.in.dto.DepositFundsCommand;

import java.math.BigDecimal;
import java.util.UUID;

public interface WalletUseCase {
    BigDecimal deposit(DepositFundsCommand cmd);

    Wallet getWalletByAccountId(UUID accountId);

    Wallet createWallet(UUID accountId);

    void applyFill(ApplyFillForm form);
}