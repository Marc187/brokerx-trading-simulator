package com.brokerx.authservice;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.brokerx.authservice.adapters.in.AuthController;
import com.brokerx.authservice.ports.in.*;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.DisabledException;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class AuthHttpTest {
  private final AccountRegistrationService registration = mock(AccountRegistrationService.class);
  private final AccountLoginService login = mock(AccountLoginService.class);
  private final org.springframework.test.web.servlet.MockMvc mvc =
      MockMvcBuilders.standaloneSetup(new AuthController(registration, login, "session")).build();

  @Test
  void rejectsInvalidRegistrationBeforePersistence() throws Exception {
    mvc.perform(
            post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
 {"email":"demo@example.test","password":"tiny","firstName":"Demo","lastName":"Test"}
 """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").exists());
    verifyNoInteractions(registration);
  }

  @Test
  void disabledAccountReturnsGenericFailure() throws Exception {
    when(login.login(any())).thenThrow(new DisabledException("private reason"));
    mvc.perform(
            post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
 {"email":"demo@example.test","password":"example-only"}
 """))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.error").value("Invalid email or password."));
  }

  @Test
  void expiredVerificationUsesJson() throws Exception {
    mvc.perform(post("/auth/verify-email").param("token", "expired"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("Invalid or expired token"));
  }

  @Test
  void logoutExpiresSession() throws Exception {
    mvc.perform(post("/auth/logout"))
        .andExpect(status().isOk())
        .andExpect(cookie().maxAge("session", 0));
  }
}
