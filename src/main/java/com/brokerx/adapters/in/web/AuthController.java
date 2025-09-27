package com.brokerx.adapters.in.web;

import com.brokerx.adapters.in.web.forms.RegisterForm;
import com.brokerx.ports.in.AccountRegistration;
import com.brokerx.ports.in.AccountRegistrationCommand;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;


@Controller
public class AuthController {
	private final AccountRegistration accountRegistration;

	public AuthController(AccountRegistration accountRegistration) {
		this.accountRegistration = accountRegistration;
	}

    @GetMapping("/register")
	public String showForm(Model model) {
        model.addAttribute("registerForm", new RegisterForm());
		return "register";
	}

    @GetMapping("/registration-pending")
    public String showSuccessPage() {
        return "registration_pending";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/register")
	public String registerAccount(@Valid @ModelAttribute("registerForm") RegisterForm form,
                                  BindingResult bindingResult,
                                  Model model) {
        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            AccountRegistrationCommand command = new AccountRegistrationCommand(
                    form.getEmail(),
                    form.getPassword(),
                    form.getFirstName(),
                    form.getLastName()
            );
            accountRegistration.register(command);

            return "redirect:/registration-pending";
        } catch (Exception e) {
            model.addAttribute("error", "Registration failed: " + e.getMessage());
            return "register";
        }
	}

    @GetMapping("/verify-email")
    public ResponseEntity<String> verifyEmail(@RequestParam String token) {
        return accountRegistration.confirmVerification(token)
                ? ResponseEntity.ok("Email verified successfully!")
                : ResponseEntity.badRequest().body("Invalid or expired token");
    }
}

