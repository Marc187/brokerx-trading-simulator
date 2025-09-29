package com.brokerx.unit.application.usecases;

import com.brokerx.application.usecases.AccountLoginService;
import com.brokerx.domain.account.Account;
import com.brokerx.ports.in.dto.AccountLoginCommand;
import com.brokerx.ports.in.dto.AccountLoginResult;
import com.brokerx.ports.out.AccountRepository;
import com.brokerx.ports.out.TokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccountLoginServiceTest {

    @Mock private AccountRepository accountRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private TokenProvider tokenProvider;

    @InjectMocks private AccountLoginService service;

    @BeforeEach
    void init() { MockitoAnnotations.openMocks(this); }

    @Test
    void shouldThrowWhenEmailNotFound() {
        var cmd = new AccountLoginCommand("nope@example.com", "secret");
        when(accountRepository.findByEmail("nope@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login(cmd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid email or password");

        verify(passwordEncoder, never()).matches(any(), any());
        verify(tokenProvider, never()).issue(any(), anyMap());
    }

    @Test
    void shouldThrowWhenPasswordMismatch() {
        var account = mock(Account.class);
        when(accountRepository.findByEmail("user@example.com")).thenReturn(Optional.of(account));
        when(account.getPasswordHash()).thenReturn("hashed");
        when(passwordEncoder.matches("bad", "hashed")).thenReturn(false);

        var cmd = new AccountLoginCommand("user@example.com", "bad");

        assertThatThrownBy(() -> service.login(cmd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid email or password");

        verify(tokenProvider, never()).issue(any(), anyMap());
    }

    @Test
    void shouldReturnTokenOnValidCredentials() {
        // arrange
        UUID id = UUID.randomUUID();
        var account = mock(Account.class);
        when(accountRepository.findByEmail("user@example.com")).thenReturn(Optional.of(account));
        when(account.getPasswordHash()).thenReturn("hashed");
        when(account.getId()).thenReturn(id);
        when(account.getEmail()).thenReturn("user@example.com");
        when(passwordEncoder.matches("correct", "hashed")).thenReturn(true);

        ArgumentCaptor<String> subjectCap = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Map<String, Object>> claimsCap = ArgumentCaptor.forClass(Map.class);
        when(tokenProvider.issue(anyString(), anyMap())).thenReturn("jwt-token");

        var cmd = new AccountLoginCommand("user@example.com", "correct");

        // act
        AccountLoginResult result = service.login(cmd);

        // assert
        assertThat(result).isNotNull();
        assertThat(result.token()).isEqualTo("jwt-token");

        verify(tokenProvider).issue(subjectCap.capture(), claimsCap.capture());
        assertThat(subjectCap.getValue()).isEqualTo(id.toString());
        assertThat(claimsCap.getValue()).containsEntry("email", "user@example.com");

        verify(passwordEncoder).matches("correct", "hashed");
    }
}
