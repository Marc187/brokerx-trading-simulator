package com.brokerx.authservice.ports.in;

import com.brokerx.authservice.ports.in.dto.AccountLoginCommand;
import com.brokerx.authservice.ports.in.dto.AccountLoginResult;

public interface AccountLogin {
    AccountLoginResult login(AccountLoginCommand cmd);
}
