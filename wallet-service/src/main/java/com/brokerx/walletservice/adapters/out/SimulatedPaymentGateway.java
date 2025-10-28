package com.brokerx.walletservice.adapters.out;

import com.brokerx.walletservice.ports.out.PaymentGateway;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class SimulatedPaymentGateway implements PaymentGateway {
  @Override
  public boolean authorizePayment(BigDecimal amount) {
    return true;
  }
}
