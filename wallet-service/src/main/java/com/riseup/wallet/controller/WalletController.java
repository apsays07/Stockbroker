package com.riseup.wallet.controller;

import com.riseup.wallet.dto.*;
import com.riseup.wallet.security.UserPrincipal;
import com.riseup.wallet.service.WalletService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping({"/api/v1/wallets", "/api/wallet"})
@Slf4j
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping
    public ResponseEntity<WalletResponse> getWallet(@AuthenticationPrincipal UserPrincipal principal) {
        UUID userId = principal.getId();
        log.info("REST: Fetching wallet for user {}", userId);
        return ResponseEntity.ok(walletService.getWallet(userId));
    }

    @GetMapping("/balance")
    public ResponseEntity<BigDecimal> getBalance(@AuthenticationPrincipal UserPrincipal principal) {
        UUID userId = principal.getId();
        log.info("REST: Fetching balance for user {}", userId);
        return ResponseEntity.ok(walletService.getBalance(userId));
    }

    @PostMapping("/deposit")
    public ResponseEntity<WalletResponse> deposit(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody DepositRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        UUID userId = principal.getId();
        log.info("REST: Deposit of {} for user {} with idempotency key {}", request.amount(), userId, idempotencyKey);
        return ResponseEntity.ok(walletService.deposit(userId, request.amount(), idempotencyKey));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<WalletResponse> withdraw(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody WithdrawRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        UUID userId = principal.getId();
        log.info("REST: Withdrawal of {} for user {} with idempotency key {}", request.amount(), userId, idempotencyKey);
        return ResponseEntity.ok(walletService.withdraw(userId, request.amount(), idempotencyKey));
    }

    @PostMapping("/reserve")
    public ResponseEntity<Void> reserve(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ReserveRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        UUID userId = principal.getId();
        log.info("REST: Reserve reservation request orderRef={} amount={} with key {}", request.orderReference(), request.amount(), idempotencyKey);
        walletService.reserveFunds(userId, request.amount(), request.orderReference(), idempotencyKey);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/release")
    public ResponseEntity<Void> release(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ReleaseRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        UUID userId = principal.getId();
        log.info("REST: Release reservation request orderRef={} amount={} with key {}", request.orderReference(), request.amount(), idempotencyKey);
        walletService.releaseFunds(userId, request.amount(), request.orderReference(), idempotencyKey);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/confirm")
    public ResponseEntity<Void> confirm(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ConfirmRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        UUID userId = principal.getId();
        log.info("REST: Confirm reservation request orderRef={} amount={} with key {}", request.orderReference(), request.amount(), idempotencyKey);
        walletService.commitReservedFunds(userId, request.amount(), request.orderReference(), idempotencyKey);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/transactions")
    public ResponseEntity<Page<WalletTransactionResponse>> getTransactions(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        UUID userId = principal.getId();
        log.info("REST: Fetching transactions for user {}", userId);
        return ResponseEntity.ok(walletService.getTransactions(userId, pageable));
    }

    @GetMapping("/reservations")
    public ResponseEntity<Page<WalletReservationResponse>> getReservations(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        UUID userId = principal.getId();
        log.info("REST: Fetching reservations for user {}", userId);
        return ResponseEntity.ok(walletService.getReservations(userId, pageable));
    }
}
