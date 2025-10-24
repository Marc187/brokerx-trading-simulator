package com.brokerx.authservice.ports.out;

import java.util.Map;

public interface TokenProvider {
    String issue(String subject, Map<String, Object> claims);

    String getSubject(String token);

    Map<String, Object> getClaims(String token);
}
