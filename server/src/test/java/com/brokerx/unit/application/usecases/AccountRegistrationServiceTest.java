package com.brokerx.unit.application.usecases;

import com.brokerx.application.usecases.AccountRegistrationService;
import com.brokerx.domain.account.Account;
import com.brokerx.ports.in.dto.AccountRegistrationCommand;
import com.brokerx.ports.out.AccountRepository;
import com.brokerx.ports.out.NotificationPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccountRegistrationServiceTest {

//    @Mock private AccountRepository accountRepository;
//    @Mock private PasswordEncoder passwordEncoder;
//    @Mock private NotificationPort notificationPort;
//
//    @InjectMocks private AccountRegistrationService service;
//
//    @BeforeEach
//    void setup() {
//        MockitoAnnotations.openMocks(this);
//    }
//
//    @Test
//    void shouldThrowIfEmailAlreadyExists() {
//        // given
//        var command = new AccountRegistrationCommand("john@example.com", "pwd123", "John", "Doe");
//        when(accountRepository.findByEmail("john@example.com")).thenReturn(Optional.of(mock(Account.class)));
//
//        // when / then
//        assertThatThrownBy(() -> service.register(command))
//                .isInstanceOf(IllegalArgumentException.class)
//                .hasMessageContaining("already in use");
//
//        verify(accountRepository, never()).save(any());
//    }
//
//    @Test
//    void shouldRegisterNewAccountAndSendVerification() {
//        // given
//        var command = new AccountRegistrationCommand("new@example.com", "pwd123", "Jane", "Smith");
//        when(accountRepository.findByEmail("new@example.com")).thenReturn(Optional.empty());
//        when(passwordEncoder.encode("pwd123")).thenReturn("hashedPwd");
//
//        // when
//        service.register(command);
//
//        // then
//        ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);
//        verify(accountRepository).save(accountCaptor.capture());
//        verify(notificationPort).sendVerificationEmail(eq("new@example.com"), anyString());
//
//        Account saved = accountCaptor.getValue();
//        assertThat(saved.getStatus()).isEqualTo(com.brokerx.domain.account.AccountStatus.PENDING);
//        assertThat(saved.getVerificationToken()).isNotNull();
//        assertThat(saved.getVerificationExpiresAt()).isAfter(Instant.now());
//    }
//
//    @Test
//    void confirmVerificationShouldReturnFalseWhenTokenNotFound() {
//        when(accountRepository.findByVerificationToken("bad-token")).thenReturn(Optional.empty());
//
//        boolean result = service.confirmVerification("bad-token");
//
//        assertThat(result).isFalse();
//        verify(accountRepository, never()).save(any());
//    }
//
//    @Test
//    void confirmVerificationShouldReturnFalseWhenExpired() {
//        Account account = mock(Account.class);
//        when(accountRepository.findByVerificationToken("token")).thenReturn(Optional.of(account));
//        when(account.getVerificationExpiresAt()).thenReturn(Instant.now().minusSeconds(10));
//
//        boolean result = service.confirmVerification("token");
//
//        assertThat(result).isFalse();
//        verify(accountRepository, never()).save(account);
//    }

//    @Test
//    void confirmVerificationShouldActivateAccountWhenValid() {
//        Account account = mock(Account.class);
//        when(accountRepository.findByVerificationToken("valid-token")).thenReturn(Optional.of(account));
//        when(account.getVerificationExpiresAt()).thenReturn(Instant.now().plusSeconds(3600));
//
//        boolean result = service.confirmVerification("valid-token");
//
//        assertThat(result).isTrue();
//        verify(account).activate();
//        verify(accountRepository).save(account);
//    }
}
