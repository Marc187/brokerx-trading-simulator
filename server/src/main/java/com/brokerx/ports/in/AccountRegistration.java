package com.brokerx.ports.in;

import com.brokerx.ports.in.dto.AccountRegistrationCommand;

public interface AccountRegistration {
  void register(AccountRegistrationCommand command);

  boolean confirmVerification(String token);
}
