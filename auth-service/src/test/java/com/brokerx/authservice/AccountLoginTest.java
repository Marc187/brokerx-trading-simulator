package com.brokerx.authservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.brokerx.authservice.application.AccountLoginServiceServiceAdapter;
import com.brokerx.authservice.domain.Account;
import com.brokerx.authservice.ports.in.dto.AccountLoginCommand;
import com.brokerx.authservice.ports.out.AccountRepository;
import com.brokerx.authservice.ports.out.TokenProvider;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;

class AccountLoginTest {
  private final AccountRepository accounts = mock(AccountRepository.class);
  private final PasswordEncoder passwords = mock(PasswordEncoder.class);
  private final TokenProvider tokens = mock(TokenProvider.class);
  private final AccountLoginServiceServiceAdapter service =
      new AccountLoginServiceServiceAdapter(accounts, passwords, tokens);
  private final Account account =
      Account.createPending("trader@example.test", "encoded", "Test", "Trader");
  private final AccountLoginCommand credentials =
      new AccountLoginCommand(account.getEmail(), "sample");

  @Test
  void pendingAccountCannotSignIn() {
    when(accounts.findByEmail(account.getEmail())).thenReturn(Optional.of(account));
    assertThrows(DisabledException.class, () -> service.login(credentials));
    verifyNoInteractions(tokens);
  }

  @Test
  void expiredVerificationDoesNotActivateAccount() {
    account.issueVerificationToken("expired", Instant.EPOCH);
    assertThrows(IllegalStateException.class, () -> account.activate("expired"));
    assertFalse(account.isActive());
  }

  @Test
  void wrongPasswordAndUnknownEmailReturnSameFailure() {
    var unknown = assertThrows(IllegalArgumentException.class, () -> service.login(credentials));
    activate();
    when(passwords.matches(credentials.password(), account.getPasswordHash())).thenReturn(false);
    var wrong = assertThrows(IllegalArgumentException.class, () -> service.login(credentials));
    assertEquals(unknown.getMessage(), wrong.getMessage());
    verifyNoInteractions(tokens);
  }

  @Test
  void activatedAccountReceivesItsOwnToken() {
    activate();
    assertNull(account.getVerificationToken());
    assertThrows(IllegalStateException.class, () -> account.activate("valid"));
    when(passwords.matches(credentials.password(), account.getPasswordHash())).thenReturn(true);
    when(tokens.issue(account.getId().toString(), Map.of("email", account.getEmail())))
        .thenReturn("issued");
    var result = service.login(credentials);
    assertEquals("issued", result.token());
    assertEquals(account.getId(), result.user().id());
  }

  private void activate() {
    account.issueVerificationToken("valid", Instant.now().plusSeconds(300));
    account.activate("valid");
    when(accounts.findByEmail(account.getEmail())).thenReturn(Optional.of(account));
  }
}
