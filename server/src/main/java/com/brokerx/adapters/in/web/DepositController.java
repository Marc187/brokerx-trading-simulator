package com.brokerx.adapters.in.web;

import com.brokerx.adapters.in.web.forms.DepositForm;
import com.brokerx.adapters.out.security.AuthPrincipal;
import com.brokerx.ports.in.DepositFunds;
import com.brokerx.ports.in.dto.DepositFundsCommand;
import com.brokerx.ports.in.dto.DepositResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.math.BigDecimal;
import java.util.UUID;

@Controller
public class DepositController {
    private final DepositFunds depositFunds;

    public DepositController(DepositFunds depositFunds) { this.depositFunds = depositFunds; }

    @PostMapping("/wallet/deposit")
    public String Desposit(@Valid @ModelAttribute("depositForm") DepositForm form,
                         @AuthenticationPrincipal AuthPrincipal principal,
                         Model model) {

        UUID accountId = principal.id();
        BigDecimal newBalance = depositFunds.deposit(new DepositFundsCommand(accountId, form.getAmount()));
        model.addAttribute("newBalance", newBalance);
        return "deposit_success";
    }

    @PostMapping("/wallet/deposit")
    public ResponseEntity<DepositResponse> deposit(
            @Valid @RequestBody DepositForm req,
            Authentication auth
    ) {
        // If your Authentication name is the accountId:
        UUID accountId = UUID.fromString(auth.getName());

        // If you use a custom principal, replace with:
        // UUID accountId = ((UserPrincipal) auth.getPrincipal()).getAccountId();

        var newBalance = depositFunds.deposit(accountId, req.amount());
        return ResponseEntity.ok(new DepositResponse(newBalance));
    }
}