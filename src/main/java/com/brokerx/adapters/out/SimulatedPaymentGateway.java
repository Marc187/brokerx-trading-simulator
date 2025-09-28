package com.brokerx.adapters.out;

import com.brokerx.ports.out.PaymentGateway;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class SimulatedPaymentGateway implements PaymentGateway {
    @Override
    public boolean authorizePayment(BigDecimal amount) {
        return true;
    }
}