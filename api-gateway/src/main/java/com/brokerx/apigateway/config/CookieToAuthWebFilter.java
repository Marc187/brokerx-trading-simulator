package com.brokerx.apigateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
public class CookieToAuthWebFilter implements WebFilter {

    @Value("${security.jwt.cookie-name}") String cookieName;

    public Mono<Void> filter(ServerWebExchange ex, WebFilterChain chain) {
        ServerHttpRequest req = ex.getRequest();
        if (req.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) return chain.filter(ex);

        HttpCookie cookie = req.getCookies().getFirst(cookieName);
        if (cookie == null || cookie.getValue().isBlank()) return chain.filter(ex);

        ServerHttpRequest mutated = req.mutate().header(HttpHeaders.AUTHORIZATION, "Bearer " + cookie.getValue()).build();
        return chain.filter(ex.mutate().request(mutated).build());
    }
}