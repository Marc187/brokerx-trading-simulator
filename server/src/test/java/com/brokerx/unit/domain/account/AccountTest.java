package com.brokerx.unit.domain.account;

import com.brokerx.domain.account.Account;
import com.brokerx.domain.account.AccountStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.*;

class AccountTest {

//    private final String EMAIL = "john@doe.com";
//    private final String PASSWORD = "hashed-pw";
//    private final String FIRST = "John";
//    private final String LAST = "Doe";
//
//    private Account account;
//
//    @BeforeEach
//    void setUp() {
//        account = Account.createPending(EMAIL, PASSWORD, FIRST, LAST);
//    }
//
//    @Test
//    void createPending_sets_pending_status_and_fields() {
//        assertThat(account.getStatus()).isEqualTo(AccountStatus.PENDING);
//        assertThat(account.getEmail()).isEqualTo(EMAIL);
//        assertThat(account.getPasswordHash()).isEqualTo(PASSWORD);
//        assertThat(account.getFirstName()).isEqualTo(FIRST);
//        assertThat(account.getLastName()).isEqualTo(LAST);
//        assertThat(account.getActivatedAt()).isNull();
//    }
//
//    @Test
//    void activate_changes_status_to_active_and_sets_timestamp() {
//        account.activate();
//
//        assertThat(account.getStatus()).isEqualTo(AccountStatus.ACTIVE);
//        assertThat(account.getActivatedAt()).isNotNull();
//        assertThat(account.getVerificationToken()).isNull();
//        assertThat(account.getVerificationExpiresAt()).isNull();
//    }
//
//    @Test
//    void activate_throws_if_not_pending() {
//        account.activate();
//
//        assertThatThrownBy(account::activate)
//                .isInstanceOf(IllegalStateException.class)
//                .hasMessage("Only PENDING accounts can be activated");
//    }
//
//    @Test
//    void reject_changes_status_to_rejected() {
//        account.reject();
//
//        assertThat(account.getStatus()).isEqualTo(AccountStatus.REJECTED);
//    }
//
//    @Test
//    void canActivateWith_returns_true_if_token_matches_and_not_expired() {
//        String token = "123456";
//        Instant expiresAt = Instant.now().plus(10, ChronoUnit.MINUTES);
//        account.issueVerificationToken(token, expiresAt);
//
//        boolean result = account.canActivateWith(token, Instant.now());
//
//        assertThat(result).isTrue();
//    }
//
//    @Test
//    void canActivateWith_returns_false_if_token_does_not_match() {
//        account.issueVerificationToken("correct", Instant.now().plusSeconds(60));
//
//        boolean result = account.canActivateWith("wrong", Instant.now());
//
//        assertThat(result).isFalse();
//    }
//
//    @Test
//    void canActivateWith_returns_false_if_token_is_null_or_expired() {
//        String token = "abc";
//        Instant expired = Instant.now().minusSeconds(10);
//        account.issueVerificationToken(token, expired);
//
//        assertThat(account.canActivateWith(token, Instant.now())).isFalse();
//        assertThat(account.canActivateWith(null, Instant.now())).isFalse();
//    }
}
