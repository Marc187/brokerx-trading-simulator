package com.brokerx.adapters.in.web;

import com.brokerx.adapters.in.web.forms.DepositForm;
import com.brokerx.adapters.out.security.AuthPrincipal;
import com.brokerx.ports.in.DepositFunds;
import com.brokerx.ports.in.dto.DepositFundsCommand;
import com.brokerx.ports.in.dto.DepositResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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
import java.util.Map;
import java.util.UUID;

@Controller
public class DepositController {
    private final DepositFunds depositFunds;

    public DepositController(DepositFunds depositFunds) {
        this.depositFunds = depositFunds;
    }

//    @GetMapping("/wallet/me")
//    public ResponseEntity<?> getMyWallet(@AuthenticationPrincipal AuthPrincipal principal) {
//        var wallet = walletService.getWalletByAccountId(principal.id());
//        return ResponseEntity.ok(new WalletResponse(wallet.getBalance()));
//    }

    @PostMapping("/wallet/deposit")
    public ResponseEntity<?> deposit(
            @Valid @RequestBody DepositForm req,
            @AuthenticationPrincipal AuthPrincipal principal
    ) {
        try {
            UUID accountId = principal.id();
            BigDecimal newBalance = depositFunds.deposit(new DepositFundsCommand(accountId, req.amount()));
            return ResponseEntity.ok(new DepositResponse(newBalance));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}