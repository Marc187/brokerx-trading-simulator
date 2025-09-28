package com.brokerx.adapters.in.web;

import com.brokerx.adapters.in.web.forms.LoginForm;
import com.brokerx.adapters.in.web.forms.RegisterForm;
import com.brokerx.adapters.out.security.JwtTokenProvider;
import com.brokerx.ports.in.AccountRegistration;
import com.brokerx.ports.in.AccountRegistrationCommand;
import com.brokerx.ports.out.TokenProvider;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Duration;
import java.util.Map;

@Controller
public class AuthController {

    private final AccountRegistration accountRegistration;
    private final AuthenticationManager authManager;
    private final TokenProvider tokenProvider;
    private final String cookieName;
    private final long ttlMinutes;

    @Value("${app.base-url}")
    private String baseUrl;

    public AuthController(AccountRegistration accountRegistration,
                          AuthenticationManager authManager,
                          JwtTokenProvider jwt,
                          @Value("${security.jwt.cookie-name}") String cookieName,
                          @Value("${security.jwt.ttl-minutes}") long ttlMinutes) {
        this.authManager = authManager;
        this.accountRegistration = accountRegistration;
        this.tokenProvider = jwt;
        this.cookieName = cookieName;
        this.ttlMinutes = ttlMinutes;
    }

    @GetMapping("/login")
    public String loginPage(@ModelAttribute("loginForm") LoginForm loginForm,
                            @ModelAttribute(name="error", binding=false) String error) {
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
    public String registerAccount(@Valid @ModelAttribute("registerForm") RegisterForm form,
                                  BindingResult bindingResult,
                                  Model model) {
        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            AccountRegistrationCommand command = new AccountRegistrationCommand(
                    form.getEmail(),
                    form.getPassword(),
                    form.getFirstName(),
                    form.getLastName()
            );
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
            String successMessage = "Email verified successfully! <br/>"
                    + "You can now login: <a href=\"" + baseUrl + "/login\">Go to Login</a>";
            return ResponseEntity.ok(successMessage);
        } else {
            return ResponseEntity.badRequest().body("Invalid or expired token");
        }
    }

    @PostMapping("/auth/login")
    public String login(@ModelAttribute LoginForm form,
                        HttpServletResponse response,
                        RedirectAttributes redirectAttributes) {
        try {
            Authentication auth = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(form.getEmail(), form.getPassword())
            );
            var user = (UserDetails) auth.getPrincipal();

            String token = tokenProvider.issue(user.getUsername(), Map.of("roles", user.getAuthorities()));

            ResponseCookie cookie = ResponseCookie.from(cookieName, token)
                    .httpOnly(true)
                    .secure(false)
                    .sameSite("Strict")
                    .path("/")
                    .maxAge(Duration.ofMinutes(ttlMinutes))
                    .build();

            response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

            return "redirect:/home";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Invalid email or password");
            redirectAttributes.addFlashAttribute("loginForm", form);
            return "redirect:/login";
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        ResponseCookie cookie = ResponseCookie.from(cookieName, "")
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path("/")
                .maxAge(0)
                .build();
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .build();
    }

}

