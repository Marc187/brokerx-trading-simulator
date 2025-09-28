package com.brokerx.ports.in.dto;

public record AccountRegistrationCommand(
    String email, String password, String firstName, String lastName) {}
