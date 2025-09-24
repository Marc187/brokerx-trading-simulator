package com.brokerx.brokerx.ports.in;

public record RegisterAccountCommand(
		String email,
		String password,
		String firstName,
		String lastName
) {}