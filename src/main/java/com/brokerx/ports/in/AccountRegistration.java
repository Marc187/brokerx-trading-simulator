package com.brokerx.ports.in;

import com.brokerx.domain.account.Account;

public interface AccountRegistration {
  Account register(AccountRegistrationCommand command);

  boolean confirmVerification(String token);
}
