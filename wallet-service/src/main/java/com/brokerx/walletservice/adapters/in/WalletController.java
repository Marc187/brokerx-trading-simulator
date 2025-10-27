package com.brokerx.walletservice.adapters.in;

import com.brokerx.walletservice.adapters.in.forms.ApplyFillForm;
import com.brokerx.walletservice.adapters.in.forms.DepositForm;
import com.brokerx.walletservice.domain.Wallet;
import com.brokerx.walletservice.ports.in.WalletService;
import com.brokerx.walletservice.ports.in.dto.DepositFundsCommand;
import com.brokerx.walletservice.ports.in.dto.DepositResponse;
import com.brokerx.walletservice.ports.in.dto.WalletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/wallets")
public class WalletController {
    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping("/{accountId}")
    public ResponseEntity<?> createWallet(@PathVariable UUID accountId) {
        Wallet wallet = walletService.createWallet(accountId);

        return ResponseEntity.ok(wallet);
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMyWallet(@AuthenticationPrincipal Jwt jwt) {
        UUID accountId = UUID.fromString(jwt.getSubject());

        Wallet wallet = walletService.getWalletByAccountId(accountId);

        return ResponseEntity.ok(new WalletResponse(wallet.getId(), wallet.getBalance()));
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<?> getWalletByAccountId(@PathVariable UUID accountId) {
        Wallet wallet = walletService.getWalletByAccountId(accountId);

        return ResponseEntity.ok(new WalletResponse(wallet.getId(), wallet.getBalance()));
    }

    @PostMapping("/deposit")
    public ResponseEntity<?> deposit(
            @Valid @RequestBody DepositForm req,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID accountId = UUID.fromString(jwt.getSubject());

        BigDecimal newBalance = walletService.deposit(new DepositFundsCommand(accountId, req.amount()));

        return ResponseEntity.ok(new DepositResponse(newBalance));
    }

    @PostMapping("/fill")
    public void settle(@RequestBody ApplyFillForm fillForm) {
        walletService.applyFill(fillForm);
    }
}