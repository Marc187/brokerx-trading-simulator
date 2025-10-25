package com.brokerx.walletservice.ports.out;

import java.math.BigDecimal;

public interface PaymentGateway {
    boolean authorizePayment(BigDecimal amount);
}