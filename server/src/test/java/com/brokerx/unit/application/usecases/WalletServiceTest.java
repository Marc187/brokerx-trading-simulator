//package com.brokerx.unit.application.usecases;
//
//import com.brokerx.application.usecases.WalletService;
//import com.brokerx.domain.account.Account;
//import com.brokerx.ports.in.dto.DepositFundsCommand;
//import com.brokerx.ports.out.AccountRepository;
//import com.brokerx.ports.out.PaymentGateway;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//
//import java.math.BigDecimal;
//import java.util.Optional;
//import java.util.UUID;
//
//import static org.assertj.core.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class WalletServiceTest {
//
//    @Mock private AccountRepository accountRepository;
//    @Mock private PaymentGateway paymentGateway;
//
//    @InjectMocks private WalletService service;
//
//    @Test
//    void shouldRejectNullOrTooSmallOrTooLargeAmount() {
//        UUID id = UUID.randomUUID();
//
//        // null amount
//        assertThatThrownBy(() -> service.deposit(new DepositFundsCommand(id, null)))
//                .isInstanceOf(IllegalArgumentException.class);
//
//        // less than 10
//        assertThatThrownBy(() -> service.deposit(new DepositFundsCommand(id, new BigDecimal("5"))))
//                .isInstanceOf(IllegalArgumentException.class);
//
//        // more than 100000
//        assertThatThrownBy(() -> service.deposit(new DepositFundsCommand(id, new BigDecimal("100001"))))
//                .isInstanceOf(IllegalArgumentException.class);
//
//        verifyNoInteractions(paymentGateway, accountRepository);
//    }
//
//    @Test
//    void shouldThrowWhenPaymentNotAccepted() {
//        UUID id = UUID.randomUUID();
//        var cmd = new DepositFundsCommand(id, new BigDecimal("100"));
//
//        when(paymentGateway.authorizePayment(new BigDecimal("100"))).thenReturn(false);
//
//        assertThatThrownBy(() -> service.deposit(cmd))
//                .isInstanceOf(IllegalStateException.class)
//                .hasMessage("Payment not accepted");
//
//        verify(paymentGateway).authorizePayment(new BigDecimal("100"));
//        verifyNoInteractions(accountRepository);
//    }
//
//    @Test
//    void shouldThrowWhenAccountNotFound() {
//        UUID id = UUID.randomUUID();
//        var cmd = new DepositFundsCommand(id, new BigDecimal("100"));
//
//        when(paymentGateway.authorizePayment(new BigDecimal("100"))).thenReturn(true);
//        when(accountRepository.findById(id)).thenReturn(Optional.empty());
//
//        assertThatThrownBy(() -> service.deposit(cmd))
//                .isInstanceOf(IllegalStateException.class)
//                .hasMessageContaining("not active or not found");
//
//        verify(accountRepository, never()).save(any());
//    }
//
//    @Test
//    void shouldCreditAccountAndSaveWhenAllGood() {
//        UUID id = UUID.randomUUID();
//        var cmd = new DepositFundsCommand(id, new BigDecimal("500"));
//
//        Account account = mock(Account.class);
//        when(paymentGateway.authorizePayment(new BigDecimal("500"))).thenReturn(true);
//        when(accountRepository.findById(id)).thenReturn(Optional.of(account));
//        when(account.credit(new BigDecimal("500"))).thenReturn(new BigDecimal("1500"));
//
//        BigDecimal result = service.deposit(cmd);
//
//        assertThat(result).isEqualTo("1500");
//
//        verify(account).credit(new BigDecimal("500"));
//        verify(accountRepository).save(account);
//    }
//}
