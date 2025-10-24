package com.brokerx.authservice.ports.in.dto;

import java.util.UUID;

public record AccountDTO(
        UUID id,
        String email,
        String firstName,
        String lastName
) {}
