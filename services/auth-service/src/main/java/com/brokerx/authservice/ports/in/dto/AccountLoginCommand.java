package com.brokerx.authservice.ports.in.dto;

import jakarta.validation.constraints.NotBlank;

public record AccountLoginCommand(@NotBlank String email, @NotBlank String password) {}
