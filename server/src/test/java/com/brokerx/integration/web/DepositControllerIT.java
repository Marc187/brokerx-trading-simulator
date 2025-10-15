package com.brokerx.integration.web;


import com.brokerx.adapters.in.web.DepositController;
import com.brokerx.adapters.out.security.AuthPrincipal;
import com.brokerx.ports.in.DepositFunds;
import com.brokerx.ports.in.dto.DepositFundsCommand;
import com.brokerx.ports.out.TokenProvider;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@WebMvcTest(controllers = DepositController.class)
class DepositControllerIT {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    DepositFunds depositFunds;

    @MockitoBean
    TokenProvider tokenProvider;

    @Test
    void depositPage_shouldRenderForm() throws Exception {
        mvc.perform(get("/deposit")
                        .with(user("user").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(view().name("deposit"))
                .andExpect(model().attributeExists("depositForm"));
    }

    @Test
    void submit_shouldCallUseCase_andRenderSuccess() throws Exception {
        UUID accountId = UUID.randomUUID();
        var principal = new AuthPrincipal(accountId, "user@example.com");
        var auth = new UsernamePasswordAuthenticationToken(
                principal, null, List.of(new SimpleGrantedAuthority("ROLE_USER")));

        when(depositFunds.deposit(any(DepositFundsCommand.class)))
                .thenReturn(new BigDecimal("1500.00"));

        mvc.perform(post("/deposit")
                        .with(csrf())
                        .with(authentication(auth))
                        .param("amount", "500.00"))
                .andExpect(status().isOk())
                .andExpect(view().name("deposit_success"))
                .andExpect(model().attributeExists("newBalance"))
                .andExpect(model().attribute("newBalance", new BigDecimal("1500.00")));

        var cmdCap = ArgumentCaptor.forClass(DepositFundsCommand.class);
        verify(depositFunds).deposit(cmdCap.capture());
        var cmd = cmdCap.getValue();
        assertThat(cmd.accountId()).isEqualTo(accountId);
        assertThat(cmd.amount()).isEqualByComparingTo("500.00");
    }

    @Test
    void submit_withoutCsrf_shouldBeRejected() throws Exception {
        UUID accountId = UUID.randomUUID();
        var principal = new AuthPrincipal(accountId, "user@example.com");
        var auth = new UsernamePasswordAuthenticationToken(
                principal, null, List.of(new SimpleGrantedAuthority("ROLE_USER")));

        mvc.perform(post("/deposit")
                        .with(authentication(auth))
                        .param("amount", "100.00"))
                .andExpect(status().isForbidden());
    }
}
