package com.brokerx.authservice.adapters.in;

import com.brokerx.authservice.adapters.in.forms.RegisterForm;
import com.brokerx.authservice.ports.in.AccountLoginService;
import com.brokerx.authservice.ports.in.AccountRegistrationService;
import com.brokerx.authservice.ports.in.dto.AccountLoginCommand;
import com.brokerx.authservice.ports.in.dto.AccountLoginResult;
import com.brokerx.authservice.ports.in.dto.AccountRegistrationCommand;

import java.util.Map;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AccountRegistrationService accountRegistrationService;
    private final AccountLoginService accountLoginService;
    private final String cookieName;

    public AuthController(
            AccountRegistrationService accountRegistrationService,
            AccountLoginService accountLoginService,
            @Value("${security.jwt.cookie-name}") String cookieName) {
        this.accountRegistrationService = accountRegistrationService;
        this.accountLoginService = accountLoginService;
        this.cookieName = cookieName;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerAccount(@RequestBody RegisterForm form) {
        log.info("[AuthController] Received request: POST /auth/register");
        try {
            log.info("[AuthController] Registration attempt for email={}", form.getEmail());

            AccountRegistrationCommand command =
                    new AccountRegistrationCommand(
                            form.getEmail(), form.getPassword(), form.getFirstName(), form.getLastName());

            accountRegistrationService.register(command);

            log.info("[AuthController] Registration successful for email={}", form.getEmail());
            return ResponseEntity.ok(Map.of("message", "Registration successful"));
        } catch (Exception e) {
            log.error("[AuthController] Registration failed for email={}: {}", form.getEmail(), e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Registration failed: " + e.getMessage()));
        }
    }

    @PostMapping("/verify-email")
    public ResponseEntity<String> verifyEmail(@RequestParam String token) {
        log.info("[AuthController] Received request: POST /auth/verify-email");
        log.info("[AuthController] Email verification attempt with token={}", token);

        if (accountRegistrationService.confirmVerification(token)) {
            log.info("[AuthController] Email verification SUCCESS for token={}", token);
            return ResponseEntity.ok().build();
        }

        log.warn("[AuthController] Email verification FAILED for token={}", token);
        return ResponseEntity.badRequest().body("Invalid or expired token");
    }

    @PostMapping("/login")
    public ResponseEntity<AccountLoginResult> login(@RequestBody AccountLoginCommand req) {
        log.info("[AuthController] Received request: POST /auth/login");
        log.info("[AuthController] Login attempt for email={}", req.email());
        try {
            AccountLoginResult result =
                    accountLoginService.login(new AccountLoginCommand(req.email(), req.password()));

            log.debug("[AuthController] Login successful, generating JWT cookie for email={}", req.email());

            var cookie =
                    ResponseCookie.from(cookieName, result.token())
                            .httpOnly(true)
                            .secure(false)
                            .sameSite("Lax")
                            .path("/")
                            .build();

            log.info("[AuthController] Login SUCCESS for email={}", req.email());
            return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body(result);
        } catch (IllegalArgumentException e) {
            log.warn("[AuthController] Login FAILED for email={}: {}", req.email(), e.getMessage());
            return ResponseEntity.status(401).build();
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<AccountLoginResult> logout() {
        log.info("[AuthController] Received request: POST /auth/logout");
        log.info("[AuthController] Logout requested");
        try {
            var cookie =
                    ResponseCookie.from(cookieName, "")
                            .httpOnly(true)
                            .secure(false)
                            .sameSite("Lax")
                            .path("/")
                            .build();

            log.info("[AuthController] Logout SUCCESS – cookie cleared");
            return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).build();
        } catch (IllegalArgumentException e) {
            log.error("[AuthController] Logout FAILED: {}", e.getMessage());
            return ResponseEntity.status(401).build();
        }
    }
}
