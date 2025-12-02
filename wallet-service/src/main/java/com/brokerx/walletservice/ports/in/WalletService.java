package com.brokerx.walletservice.ports.in;

import com.brokerx.walletservice.ports.in.dto.ApplyFillCommand;
import com.brokerx.walletservice.ports.in.dto.DepositFundsCommand;
import com.brokerx.walletservice.ports.in.dto.WalletDTO;

import java.math.BigDecimal;
import java.util.UUID;

public interface WalletService {
  BigDecimal deposit(DepositFundsCommand cmd);

  WalletDTO getWalletByAccountId(UUID accountId);

  WalletDTO createWallet(UUID accountId);

  void applyFill(ApplyFillCommand applyFillCommand);
}
