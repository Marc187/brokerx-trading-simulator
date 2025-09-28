package com.brokerx.ports.in;

import com.brokerx.domain.account.Account;
import com.brokerx.ports.in.dto.AccountRegistrationCommand;

public interface AccountRegistration {
  Account register(AccountRegistrationCommand command);

  boolean confirmVerification(String token);
}
