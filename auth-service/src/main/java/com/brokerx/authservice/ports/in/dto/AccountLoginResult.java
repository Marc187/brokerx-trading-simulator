package com.brokerx.authservice.ports.in.dto;

public record AccountLoginResult(String token,  AccountDTO user) {}

