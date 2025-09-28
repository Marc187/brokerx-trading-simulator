package com.brokerx.ports.out;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;

import java.util.Map;

public interface TokenProvider {
    String issue(String subject, Map<String, Object> claims);
    boolean isValid(String token);
    public Jws<Claims> parse(String token);
}