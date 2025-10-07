package com.brokerx.adapters.in.web;

import com.brokerx.adapters.out.security.AuthPrincipal;
import com.brokerx.domain.account.Account;
import com.brokerx.ports.out.AccountRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    private final AccountRepository accountRepository;

    public HomeController(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @GetMapping("/home")
    public String home(Model model, @AuthenticationPrincipal AuthPrincipal principal) {
        Account account = accountRepository.findById(principal.id())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        model.addAttribute("account", account);
        return "home";
    }
}
