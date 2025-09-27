package com.brokerx.ports.in;

public record AccountRegistrationCommand(
		String email,
		String password,
		String firstName,
		String lastName
) {}