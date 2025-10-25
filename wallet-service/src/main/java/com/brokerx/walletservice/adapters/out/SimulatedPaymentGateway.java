package com.brokerx.walletservice.adapters.out;

import com.brokerx.walletservice.ports.out.PaymentGateway;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class SimulatedPaymentGateway implements PaymentGateway {
    @Override
    public boolean authorizePayment(BigDecimal amount) {
        return true;
    }
}