package com.brokerx.brokerx.adapters.web;

import com.brokerx.brokerx.adapters.persistence.AccountRepository;
import org.springframework.stereotype.Controller;     // <-- use Controller
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccountController {

	private final AccountRepository accountRepository;

	public AccountController(AccountRepository accountRepository) {
		this.accountRepository = accountRepository;
	}

	@GetMapping("/accounts")
	public String listAccounts(Model model) {
		model.addAttribute("accounts", accountRepository.findAll());
		return "accounts";   // renders src/main/resources/templates/accounts.html
	}
}
