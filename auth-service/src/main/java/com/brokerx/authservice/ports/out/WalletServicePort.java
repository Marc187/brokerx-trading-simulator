package com.brokerx.authservice.ports.out;

import java.util.UUID;

public interface WalletServicePort {
    void createWalletForAccount(UUID accountId);
}