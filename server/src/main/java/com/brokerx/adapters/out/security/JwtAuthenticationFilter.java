package com.brokerx.adapters.out.security;

import com.brokerx.ports.out.TokenProvider;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private final TokenProvider tokenProvider;
    private final String cookieName;

    public JwtAuthenticationFilter(TokenProvider tokenProvider,
                                   @Value("${security.jwt.cookie-name}") String cookieName) {
        this.tokenProvider = tokenProvider;
        this.cookieName = cookieName;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {

        String token = null;

        // Bearer token
        var header = req.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            token = header.substring(7);
        }



        log.info("[JWT] filter hit: {} {}", req.getMethod(), req.getRequestURI());
        log.info("[JWT] Authorization header present: {}", header != null);

        if (req.getCookies() == null) {
            log.info("[JWT] No cookies on request");
        } else {
            for (Cookie c : req.getCookies()) {
                log.info("[JWT] Cookie {}={}", c.getName(), c.getValue());
            }
        }

        // Cookie
        if (token == null && req.getCookies() != null) {
            for (Cookie c : req.getCookies()) {
                log.info("[JWT] Cookie {}={}", c.getName(), c.getValue());

                if (cookieName.equals(c.getName())) {
                    token = c.getValue();
                    log.info("[JWT] COOKIE HAS BEEN SET AS TOKEN: {}", token);
                    break;
                }
            }
        }

        if (token != null) {
            try {
                String uuidStr = tokenProvider.getSubject(token);
                var claims = tokenProvider.getClaims(token);
                String email = (String) claims.get("email");

                AuthPrincipal principal = new AuthPrincipal(UUID.fromString(uuidStr), email);
                var auth = new UsernamePasswordAuthenticationToken(principal, null, List.of());
                auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (Exception ignored) {}
        }
        chain.doFilter(req, res);
    }
}
