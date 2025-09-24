package com.brokerx.brokerx.adapters.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "accounts")
public class AccountEntity {

	@Id
	@Column(columnDefinition = "id")
	private String id;

	@Column(nullable = false, unique = true)
	private String email;

	@Column(name = "password_hash", nullable = false)
	private String passwordHash;

	@Column(name = "first_name", nullable = false)
	private String firstName;

	@Column(name = "last_name", nullable = false)
	private String lastName;

	@Column(nullable = false)
	private String status;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	protected AccountEntity() {}

	public AccountEntity(String id, String email, String passwordHash, String firstName, String lastName, String status, Instant createdAt) {
		this.id = id;
		this.email = email;
		this.passwordHash = passwordHash;
		this.firstName = firstName;
		this.lastName = lastName;
		this.status = status;
		this.createdAt = createdAt;
	}

	public String getId() { return id; }
	public String getEmail() { return email; }
	public String getPasswordHash() { return passwordHash; }
	public String getFirstName() { return firstName; }
	public String getLastName() { return lastName; }
	public String getStatus() { return status; }
	public Instant getCreatedAt() { return createdAt; }

	public void setEmail(String email) { this.email = email; }
	public void getPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
	public void setFullName(String firstName) { this.firstName = firstName; }
	public void setLastName(String lastName) { this.lastName = lastName; }
	public void setStatus(String status) { this.status = status; }
}