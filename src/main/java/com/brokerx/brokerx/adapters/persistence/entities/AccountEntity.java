package com.brokerx.brokerx.adapters.persistence.entities;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "accounts")
public class AccountEntity {

	@Id
	@Column(columnDefinition = "UUID")
	private UUID id;

	@Column(nullable = false, unique = true)
	private String email;

	@Column(name = "hashed_password", nullable = false)
	private String hashedPassword;

	@Column(name = "first_name", nullable = false)
	private String firstName;

	@Column(name = "last_name", nullable = false)
	private String lastName;

	@Column(nullable = false)
	private String status;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	protected AccountEntity() {}

	public AccountEntity(UUID id, String email, String hashedPassword, String firstName, String lastName, String status, Instant createdAt) {
		this.id = id;
		this.email = email;
		this.hashedPassword = hashedPassword;
		this.firstName = firstName;
		this.lastName = lastName;
		this.status = status;
		this.createdAt = createdAt;
	}

	public UUID getId() { return id; }
	public String getEmail() { return email; }
	public String getHashedPassword() { return hashedPassword; }
	public String getFirstName() { return firstName; }
	public String getLastName() { return lastName; }
	public String getStatus() { return status; }
	public Instant getCreatedAt() { return createdAt; }

	public void setEmail(String email) { this.email = email; }
	public void setHashedPassword(String hashedPassword) { this.hashedPassword = hashedPassword; }
	public void setFullName(String firstName) { this.firstName = firstName; }
	public void setLastName(String lastName) { this.lastName = lastName; }
	public void setStatus(String status) { this.status = status; }
}
