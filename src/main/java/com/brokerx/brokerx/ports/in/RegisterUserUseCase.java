package com.brokerx.brokerx.ports.in;

import com.brokerx.brokerx.domain.account.Account;

public interface RegisterUserUseCase {
	Account register(RegisterAccountCommand command);
	void confirmVerification(String userId, String otpCode);
}