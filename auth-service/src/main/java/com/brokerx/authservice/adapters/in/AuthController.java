package com.brokerx.authservice.adapters.in;

import com.brokerx.authservice.adapters.in.forms.RegisterForm;
import com.brokerx.authservice.ports.in.AccountLoginService;
import com.brokerx.authservice.ports.in.AccountRegistrationService;
import com.brokerx.authservice.ports.in.dto.AccountLoginCommand;
import com.brokerx.authservice.ports.in.dto.AccountLoginResult;
import com.brokerx.authservice.ports.in.dto.AccountRegistrationCommand;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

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
        try {
            AccountRegistrationCommand command = new AccountRegistrationCommand(
                    form.getEmail(),
                    form.getPassword(),
                    form.getFirstName(),
                    form.getLastName());

            accountRegistrationService.register(command);

            return ResponseEntity.ok(Map.of("message", "Registration successful"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Registration failed: " + e.getMessage()));
        }
    }

    @PostMapping("/verify-email")
    public ResponseEntity<String> verifyEmail(@RequestParam String token) {
        if (accountRegistrationService.confirmVerification(token)) {
            return ResponseEntity.ok().build();
        }

        return ResponseEntity.badRequest().body("Invalid or expired token");
    }

    @PostMapping("/login")
    public ResponseEntity<AccountLoginResult> login(@RequestBody AccountLoginCommand req) {
        try {
            AccountLoginResult result = accountLoginService.login(new AccountLoginCommand(req.email(), req.password()));

            var cookie = ResponseCookie.from(cookieName, result.token())
                    .httpOnly(true)
                    .secure(false)
                    .sameSite("Lax")
                    .path("/")
                    .build();

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, cookie.toString())
                    .body(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(401).build();
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<AccountLoginResult> logout() {
        try {

            var cookie = ResponseCookie.from(cookieName, "")
                    .httpOnly(true)
                    .secure(false)
                    .sameSite("Lax")
                    .path("/")
                    .build();

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, cookie.toString())
                    .build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(401).build();
        }
    }
}
