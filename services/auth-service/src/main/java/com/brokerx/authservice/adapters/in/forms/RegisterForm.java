package com.brokerx.authservice.adapters.in.forms;

import jakarta.validation.constraints.*;
import java.nio.charset.StandardCharsets;

public record RegisterForm(
    @NotBlank @Email @Size(max = 255) String email,
    @NotBlank @Size(min = 8, max = 72) String password,
    @NotBlank @Size(max = 100) String firstName,
    @NotBlank @Size(max = 100) String lastName) {
  @Override
  public String toString() {
    return "RegisterForm[redacted]";
  }

  @AssertTrue(message = "Password must fit within 72 UTF-8 bytes")
  public boolean isPasswordWithinLimit() {
    return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
  }
}
