package com.brokerx.ports.in;

import com.brokerx.ports.in.dto.AccountLoginCommand;
import com.brokerx.ports.in.dto.AccountLoginResult;

public interface AccountLogin {
    AccountLoginResult login(AccountLoginCommand cmd);
}
