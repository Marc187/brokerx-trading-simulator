package com.brokerx.adapters.in.web;

import com.brokerx.adapters.in.web.forms.DepositForm;
import com.brokerx.adapters.out.security.AuthPrincipal;
import com.brokerx.domain.account.Wallet;
import com.brokerx.ports.in.WalletUseCase;
import com.brokerx.ports.in.dto.DepositFundsCommand;
import com.brokerx.ports.in.dto.DepositResponse;
import com.brokerx.ports.in.dto.WalletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@Controller
public class WalletController {
    private final WalletUseCase walletService;

    public WalletController(WalletUseCase walletService) {
        this.walletService = walletService;
    }

    @GetMapping("/wallet/me")
    public ResponseEntity<?> getMyWallet(@AuthenticationPrincipal AuthPrincipal principal) {
        Wallet wallet = walletService.getWalletByAccountId(principal.id());

        return ResponseEntity.ok(new WalletResponse(wallet.getId(), wallet.getBalance()));
    }

    @PostMapping("/wallet/deposit")
    public ResponseEntity<?> deposit(
            @Valid @RequestBody DepositForm req,
            @AuthenticationPrincipal AuthPrincipal principal
    ) {
        UUID accountId = principal.id();
        BigDecimal newBalance = walletService.deposit(new DepositFundsCommand(accountId, req.amount()));
        return ResponseEntity.ok(new DepositResponse(newBalance));
    }
}