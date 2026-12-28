package com.brokerx.authservice.ports.in.dto;

public record AccountRegistrationCommand(
    String email, String password, String firstName, String lastName) {}
