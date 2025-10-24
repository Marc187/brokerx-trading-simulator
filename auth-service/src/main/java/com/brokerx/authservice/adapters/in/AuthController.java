package com.brokerx.authservice.adapters.in;

import com.brokerx.authservice.adapters.in.forms.RegisterForm;
import com.brokerx.authservice.ports.in.AccountLogin;
import com.brokerx.authservice.ports.in.AccountRegistration;
import com.brokerx.authservice.ports.in.AccountLogin;
import com.brokerx.authservice.ports.in.dto.AccountLoginCommand;
import com.brokerx.authservice.ports.in.dto.AccountLoginResult;
import com.brokerx.authservice.ports.in.dto.AccountRegistrationCommand;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;


import java.util.Map;

@Controller
public class AuthController {

    private final AccountRegistration accountRegistration;
    private final AccountLogin accountLogin;
    private final String cookieName;

    public AuthController(
            AccountRegistration accountRegistration,
            AccountLogin accountLogin,
            @Value("${security.jwt.cookie-name}") String cookieName) {
        this.accountRegistration = accountRegistration;
        this.accountLogin = accountLogin;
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

            accountRegistration.register(command);

            return ResponseEntity.ok(Map.of("message", "Registration successful"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Registration failed: " + e.getMessage()));
        }
    }

    @PostMapping("/verify-email")
    public ResponseEntity<String> verifyEmail(@RequestParam String token) {
        if (accountRegistration.confirmVerification(token)) {
            return ResponseEntity.ok().build();
        }

        return ResponseEntity.badRequest().body("Invalid or expired token");
    }

    @PostMapping("/login")
    public ResponseEntity<AccountLoginResult> login(@RequestBody AccountLoginCommand req) {
        try {
            AccountLoginResult result = accountLogin.login(new AccountLoginCommand(req.email(), req.password()));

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
