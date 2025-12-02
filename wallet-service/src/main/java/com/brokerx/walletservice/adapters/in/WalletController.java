package com.brokerx.walletservice.adapters.in;

import com.brokerx.walletservice.ports.in.dto.*;
import com.brokerx.walletservice.adapters.in.forms.DepositForm;
import com.brokerx.walletservice.domain.Wallet;
import com.brokerx.walletservice.ports.in.WalletService;
import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/wallets")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping("/{accountId}")
    public ResponseEntity<?> createWallet(@PathVariable UUID accountId) {
        log.info("[WalletController] Received request: POST /wallets/{}", accountId);
        log.info("[WalletController] Creating wallet for accountId={}", accountId);

        WalletDTO wallet = walletService.createWallet(accountId);

        log.info("[WalletController] Wallet created for accountId={}", accountId);
        return ResponseEntity.ok(wallet);
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMyWallet(@AuthenticationPrincipal Jwt jwt) {
        log.info("[WalletController] Received request: GET /wallets/me");

        UUID accountId = UUID.fromString(jwt.getSubject());
        log.info("[WalletController] Fetching wallet for authenticated accountId={}", accountId);

        WalletDTO wallet = walletService.getWalletByAccountId(accountId);

        return ResponseEntity.ok(wallet);
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<?> getWalletByAccountId(@PathVariable UUID accountId) {
        log.info("[WalletController] Received request: GET /wallets/{}", accountId);

        WalletDTO wallet = walletService.getWalletByAccountId(accountId);

        return ResponseEntity.ok(wallet);
    }

    @PostMapping("/deposit")
    public ResponseEntity<?> deposit(
            @Valid @RequestBody DepositForm req, @AuthenticationPrincipal Jwt jwt) {
        log.info("[WalletController] Received request: POST /wallets/deposit");

        UUID accountId = UUID.fromString(jwt.getSubject());
        log.info("[WalletController] Deposit request: accountId={} amount={}", accountId, req.amount());

        BigDecimal newBalance = walletService.deposit(
                new DepositFundsCommand(accountId, req.amount()));

        log.info("[WalletController] Deposit SUCCESS: accountId={} newBalance={}", accountId, newBalance);

        return ResponseEntity.ok(new DepositResponse(newBalance));
    }

    @PostMapping("/fill")
    public void settle(@RequestBody ApplyFillCommand fillCommand) {
        log.info("[WalletController] Received request: POST /wallets/fill");
        log.info("[WalletController] Applying fill: buyerAccountId={} sellerAccountId={} symbol={} qty={} price={}",
                fillCommand.buyerAccountId(),
                fillCommand.sellerAccountId(),
                fillCommand.symbol(),
                fillCommand.quantity(),
                fillCommand.price());

        walletService.applyFill(fillCommand);
    }
}
