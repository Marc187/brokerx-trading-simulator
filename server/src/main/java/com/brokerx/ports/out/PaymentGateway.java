package com.brokerx.ports.out;

import java.math.BigDecimal;

public interface PaymentGateway {
    boolean authorizePayment(BigDecimal amount);
}