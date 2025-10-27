package com.brokerx.authservice.ports.in;

import com.brokerx.authservice.ports.in.dto.AccountRegistrationCommand;

public interface AccountRegistrationService {
    void register(AccountRegistrationCommand command);

    boolean confirmVerification(String token);
}
