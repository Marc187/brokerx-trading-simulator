package com.brokerx.brokerx.application.usecases;

import com.brokerx.brokerx.domain.account.Account;
import com.brokerx.brokerx.ports.in.RegisterAccountCommand;
import com.brokerx.brokerx.ports.in.RegisterUserUseCase;
import com.brokerx.brokerx.ports.out.AccountRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class RegisterAccountService implements RegisterUserUseCase {

	private final AccountRepository accountRepository;
//	private final KycVerificationPort kycVerificationPort;
//	private final NotificationPort notificationPort;

	public RegisterAccountService(AccountRepository userRepository) {
		this.accountRepository = userRepository;
//		this.kycVerificationPort = kycVerificationPort;
//		this.notificationPort = notificationPort;
	}

	@Override
	public Account register(RegisterAccountCommand command) {
		accountRepository.findByEmail(command.email()).ifPresent(u -> {
			throw new IllegalArgumentException("Email déjà utilisé");
		});

//		if (!kycVerificationPort.verifyIdentity(command.email(), command.phone())) {
//			throw new IllegalArgumentException("Échec de la vérification KYC");
//		}

		Account account = new Account(
				UUID.randomUUID().toString(),
				command.email(),
				hashPassword(command.password()),
				command.firstName(),
				command.lastName()
		);

		accountRepository.save(account);

//		notificationPort.sendVerificationLink(account.getId(), account.getEmail());

		return account;
	}

	@Override
	public void confirmVerification(String userId, String otpCode) {
//		User user = accountRepository.findById(userId)
//				.orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));
//
//		// Ici, normalement, on valide OTP
//		if ("123456".equals(otpCode)) {
//			user.activate();
//			accountRepository.save(user);
//		} else {
//			user.reject();
//			accountRepository.save(user);
//		}
	}

	private String hashPassword(String password) {
		// À remplacer par BCrypt/Argon2
		return Integer.toHexString(password.hashCode());
	}
}