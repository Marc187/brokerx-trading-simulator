package com.brokerx.adapters.out.security;


import java.util.UUID;

public record AuthPrincipal(UUID id, String email) {}