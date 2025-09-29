package com.brokerx.unit.adapters.out.security;

import com.brokerx.adapters.out.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.*;

class JwtTokenProviderTest {

    private JwtTokenProvider jwt;

    @BeforeEach
    void setup() {
        String secret = "12345678901234567890123456789012";
        jwt = new JwtTokenProvider(secret, "brokerx-test", 5); // 5 minutes TTL
    }

    @Test
    void shouldIssueAndParseToken() {
        String subject = "user-123";
        Map<String, Object> claims = Map.of("email", "user@example.com");

        String token = jwt.issue(subject, claims);

        assertThat(token).isNotBlank();

        String parsedSubject = jwt.getSubject(token);
        Map<String, Object> parsedClaims = jwt.getClaims(token);

        assertThat(parsedSubject).isEqualTo("user-123");
        assertThat(parsedClaims).containsEntry("email", "user@example.com");
        assertThat(parsedClaims).containsEntry("iss", "brokerx-test"); // issuer claim
    }

    @Test
    void shouldIncludeExpirationAndIssuedAt() {
        String token = jwt.issue("abc", Map.of());
        Map<String, Object> claims = jwt.getClaims(token);

        assertThat(claims).containsKeys("iat", "exp");
        assertThat((Integer) claims.get("exp"))
                .isGreaterThan((Integer) claims.get("iat"));
    }

    @Test
    void shouldThrowWhenTokenTampered() {
        String token = jwt.issue("abc", Map.of());
        String tampered = token.substring(0, token.length() - 2) + "zz";

        assertThatThrownBy(() -> jwt.getSubject(tampered))
                .isInstanceOf(Exception.class); // JwtException or SignatureException
    }
}
