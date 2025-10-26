package com.brokerx.orderservice.ports.out;

import java.math.BigDecimal;
import java.util.UUID;

public interface WalletServicePort {

    void ensureWallet(UUID accountId);

    BigDecimal getBalance(UUID accountId);

}