package com.brokerx.brokerx.domain.account;

import java.time.LocalDate;

public class Account {
	private final String id;
	private final String email;
	private final String passwordHash;
	private final String firstName;
	private final String lastName;
	private AccountStatus status;

	public Account(String id, String email, String passwordHash, String firstName, String lastName) {
		this.id = id;
		this.email = email;
		this.passwordHash = passwordHash;
		this.firstName = firstName;
		this.lastName = lastName;
		this.status = AccountStatus.PENDING;
	}

	public void activate() {
		this.status = AccountStatus.ACTIVE;
	}

	public void reject() {
		this.status = AccountStatus.REJECTED;
	}

	public String getId() { return id; }
	public String getEmail() { return email; }
	public String getPasswordHash() { return passwordHash; }
	public String getFirstName() { return firstName; }
	public String getLastName() { return lastName; }
	public AccountStatus getStatus() { return status; }
}
