package com.brokerx.authservice.ports.in;

import com.brokerx.authservice.ports.in.dto.AccountRegistrationCommand;

public interface AccountRegistration {
    void register(AccountRegistrationCommand command);

    boolean confirmVerification(String token);
}
