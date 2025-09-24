package com.brokerx.brokerx.adapters.web;


import com.brokerx.brokerx.application.usecases.RegisterAccountService;
import com.brokerx.brokerx.domain.account.Account;
import com.brokerx.brokerx.ports.in.RegisterAccountCommand;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;


@Controller
@RequestMapping("/register")
public class RegisterController {
	private final RegisterAccountService registerAccountService;

	public RegisterController(RegisterAccountService registerAccountService) {
		this.registerAccountService = registerAccountService;
	}

	@GetMapping
	public String showForm() {
		return "register";
	}

	@PostMapping
	public String registerAccount(@RequestParam String email,
								  @RequestParam String password,
								  @RequestParam String firstName,
								  @RequestParam String lastName) {
		RegisterAccountCommand cmd = new RegisterAccountCommand(email, password, firstName, lastName);
		Account account= registerAccountService.register(cmd);
		return "registration_pending";
	}

//	@GetMapping("/confirm")
//	public String confirm(@RequestParam String userId,
//						  @RequestParam String otp,
//						  Model model) {
//		registerUserService.confirmVerification(userId, otp);
//		model.addAttribute("status", "Vérification complétée !");
//		return "registration_success";
//	}
}