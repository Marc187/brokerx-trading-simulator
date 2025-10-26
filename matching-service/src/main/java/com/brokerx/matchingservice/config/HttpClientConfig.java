package com.brokerx.matchingservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.BearerTokenAuthentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
class HttpClientConfig {

    @Bean
    WebClient walletWebClient() {
        return WebClient.builder()
                .baseUrl("http://api-gateway:8080/api/v1/")
                .filter(bearerFromSecurityContext())
                .build();
    }

    private ExchangeFilterFunction bearerFromSecurityContext() {
        return (request, next) -> {
            String token = currentJwtTokenValue();
            if (token == null || token.isBlank()) {
                return next.exchange(request);
            }
            ClientRequest withAuth = ClientRequest.from(request)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .build();
            return next.exchange(withAuth);
        };
    }

    private String currentJwtTokenValue() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            return jwtAuth.getToken().getTokenValue();
        }
        if (auth instanceof BearerTokenAuthentication bearer) {
            return bearer.getToken().getTokenValue();
        }
        return null;
    }
}