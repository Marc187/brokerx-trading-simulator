package com.brokerx.adapters.in.web;

import com.brokerx.adapters.in.web.forms.DepositForm;
import com.brokerx.adapters.out.security.AuthPrincipal;
import com.brokerx.ports.in.DepositFunds;
import com.brokerx.ports.in.DepositFundsCommand;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.UUID;

@Controller
public class DepositController {
    private final DepositFunds depositFunds;

    public DepositController(DepositFunds depositFunds) { this.depositFunds = depositFunds; }


    @GetMapping("/deposit")
    public String depositPage(Model model) {
        model.addAttribute("depositForm", new DepositForm());
        return "deposit";
    }


    @PostMapping("/deposit")
    public String submit(@Valid @ModelAttribute("depositForm") DepositForm form,
                         @AuthenticationPrincipal AuthPrincipal principal,
                         Model model) {

        UUID accountId = principal.id();
        BigDecimal newBalance = depositFunds.deposit(new DepositFundsCommand(accountId, form.getAmount()));
        model.addAttribute("newBalance", newBalance);
        return "deposit_success";
    }
}