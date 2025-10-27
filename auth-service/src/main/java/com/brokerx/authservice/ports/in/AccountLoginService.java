package com.brokerx.authservice.ports.in;

import com.brokerx.authservice.ports.in.dto.AccountLoginCommand;
import com.brokerx.authservice.ports.in.dto.AccountLoginResult;

public interface AccountLoginService {
    AccountLoginResult login(AccountLoginCommand cmd);
}
