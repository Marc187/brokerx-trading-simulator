package com.brokerx.authservice.adapters.in;

import com.brokerx.authservice.adapters.in.forms.RegisterForm;
import com.brokerx.authservice.ports.in.AccountLoginService;
import com.brokerx.authservice.ports.in.AccountRegistrationService;
import com.brokerx.authservice.ports.in.dto.AccountLoginCommand;
import com.brokerx.authservice.ports.in.dto.AccountLoginResult;
import com.brokerx.authservice.ports.in.dto.AccountRegistrationCommand;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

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
  public ResponseEntity<?> registerAccount(@Valid @RequestBody RegisterForm form) {
    try {
      accountRegistrationService.register(
          new AccountRegistrationCommand(
              form.email(), form.password(), form.firstName(), form.lastName()));
      return ResponseEntity.ok(Map.of("message", "Registration successful"));
    } catch (IllegalArgumentException e) {
      return error(HttpStatus.CONFLICT, "Registration unavailable for this email.");
    } catch (MailException e) {
      return error(
          HttpStatus.SERVICE_UNAVAILABLE, "Verification email unavailable. Please retry later.");
    }
  }

  @PostMapping("/verify-email")
  public ResponseEntity<?> verifyEmail(@RequestParam String token) {
    if (accountRegistrationService.confirmVerification(token)) return ResponseEntity.ok().build();
    return error(HttpStatus.BAD_REQUEST, "Invalid or expired token");
  }

  @PostMapping("/login")
  public ResponseEntity<?> login(@Valid @RequestBody AccountLoginCommand req) {
    try {
      AccountLoginResult result = accountLoginService.login(req);
      var cookie =
          ResponseCookie.from(cookieName, result.token())
              .httpOnly(true)
              .sameSite("Lax")
              .path("/")
              .build();
      return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body(result);
    } catch (IllegalArgumentException | DisabledException e) {
      return error(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
    }
  }

  @PostMapping("/logout")
  public ResponseEntity<Void> logout() {
    var cookie =
        ResponseCookie.from(cookieName, "")
            .httpOnly(true)
            .sameSite("Lax")
            .path("/")
            .maxAge(0)
            .build();
    return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).build();
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ResponseEntity<?> invalidRequest(MethodArgumentNotValidException exception) {
    return error(
        HttpStatus.BAD_REQUEST,
        exception.getBindingResult().getTarget() instanceof RegisterForm
            ? "Enter a valid email, both names and a password of at least 8 characters (maximum 72 bytes)."
            : "Email and password are required.");
  }

  private ResponseEntity<Map<String, String>> error(HttpStatus status, String message) {
    return ResponseEntity.status(status).body(Map.of("error", message));
  }
}
