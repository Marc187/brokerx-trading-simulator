package com.brokerx.adapters.in.web;

import com.brokerx.adapters.in.web.forms.LoginForm;
import com.brokerx.adapters.in.web.forms.RegisterForm;
import com.brokerx.ports.in.AccountLogin;
import com.brokerx.ports.in.AccountRegistration;
import com.brokerx.ports.in.dto.AccountLoginCommand;
import com.brokerx.ports.in.dto.AccountLoginResult;
import com.brokerx.ports.in.dto.AccountRegistrationCommand;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final AccountRegistration accountRegistration;
    private final AccountLogin accountLogin;
    private final String cookieName;

    @Value("${app.base-url}")
    private String baseUrl;

    public AuthController(
            AccountRegistration accountRegistration,
            AuthenticationManager authManager,
            AccountLogin accountLogin,
            @Value("${security.jwt.cookie-name}") String cookieName,
            @Value("${security.jwt.ttl-minutes}") long ttlMinutes) {
        this.accountRegistration = accountRegistration;
        this.accountLogin = accountLogin;
        this.cookieName = cookieName;
    }

    @GetMapping("/login")
    public String loginPage(
            @ModelAttribute("loginForm") LoginForm loginForm,
            @ModelAttribute(name = "error", binding = false) String error) {
        return "login";
    }

    @GetMapping("/register")
    public String showForm(Model model) {
        model.addAttribute("registerForm", new RegisterForm());
        return "register";
    }

    @GetMapping("/registration-pending")
    public String showSuccessPage() {
        return "registration_pending";
    }

    @PostMapping("/register")
    public String registerAccount(
            @Valid @ModelAttribute("registerForm") RegisterForm form,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            AccountRegistrationCommand command =
                    new AccountRegistrationCommand(
                            form.getEmail(), form.getPassword(), form.getFirstName(), form.getLastName());
            accountRegistration.register(command);

            return "redirect:/registration-pending";
        } catch (Exception e) {
            model.addAttribute("error", "Registration failed: " + e.getMessage());
            return "register";
        }
    }

    @GetMapping("/verify-email")
    public ResponseEntity<String> verifyEmail(@RequestParam String token) {
        if (accountRegistration.confirmVerification(token)) {
            String successMessage =
                    "Email verified successfully! <br/>"
                            + "You can now login: <a href=\""
                            + baseUrl
                            + "/login\">Go to Login</a>";
            return ResponseEntity.ok(successMessage);
        } else {
            return ResponseEntity.badRequest().body("Invalid or expired token");
        }
    }

    @PostMapping("/auth/login")
    public ResponseEntity<AccountLoginResult> login(@RequestBody AccountLoginCommand req) {
        try {
            AccountLoginResult result = accountLogin.login(new AccountLoginCommand(req.email(), req.password()));

            var cookie = ResponseCookie.from(cookieName, result.token())
                    .httpOnly(false)
                    .secure(false)
                    .sameSite("Lax")
                    .path("/")
                    .build();

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, cookie.toString())
                    .body(new AccountLoginResult(result.token()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(401).build();
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        ResponseCookie cookie =
                ResponseCookie.from(cookieName, "")
                        .httpOnly(true)
                        .secure(true)
                        .sameSite("Strict")
                        .path("/")
                        .maxAge(0)
                        .build();
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie.toString()).build();
    }
}
