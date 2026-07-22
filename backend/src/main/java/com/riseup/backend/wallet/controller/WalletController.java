package com.riseup.backend.wallet.controller;

import com.riseup.backend.core.dto.ApiResponse;
import com.riseup.backend.security.model.UserPrincipal;
import com.riseup.backend.wallet.dto.request.DepositRequest;
import com.riseup.backend.wallet.dto.request.WithdrawRequest;
import com.riseup.backend.wallet.dto.response.WalletResponse;
import com.riseup.backend.wallet.dto.response.WalletTransactionResponse;
import com.riseup.backend.wallet.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/api/wallet")
@Tag(name = "Wallet", description = "Endpoints for managing user wallets, balances, deposits, and withdrawals")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping
    @Operation(summary = "Get Wallet Balance", description = "Retrieves current available and blocked balances for the user")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Wallet details successfully retrieved"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User is not authenticated")
    })
    public ResponseEntity<ApiResponse<WalletResponse>> getWallet(
            @AuthenticationPrincipal UserPrincipal principal) {
        WalletResponse response = walletService.getWallet(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Wallet balance retrieved successfully"));
    }

    @PostMapping("/deposit")
    @Operation(summary = "Deposit Funds", description = "Deposits the specified amount into the user's wallet")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Funds deposited successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid deposit amount / Validation failed"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User is not authenticated")
    })
    public ResponseEntity<ApiResponse<WalletResponse>> deposit(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody DepositRequest request) {
        WalletResponse response = walletService.deposit(principal.getId(), request);
        return ResponseEntity.ok(ApiResponse.success(response, "Funds deposited successfully"));
    }

    @PostMapping("/withdraw")
    @Operation(summary = "Withdraw Funds", description = "Withdraws the specified amount from the user's wallet if balance is available")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Funds withdrawn successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Insufficient funds / Invalid amount"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User is not authenticated")
    })
    public ResponseEntity<ApiResponse<WalletResponse>> withdraw(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody WithdrawRequest request) {
        WalletResponse response = walletService.withdraw(principal.getId(), request);
        return ResponseEntity.ok(ApiResponse.success(response, "Funds withdrawn successfully"));
    }

    @GetMapping("/transactions")
    @Operation(summary = "Get Transaction History", description = "Retrieves a paginated list of wallet deposits, withdrawals, and blocks")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Transaction history successfully retrieved"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User is not authenticated")
    })
    public ResponseEntity<ApiResponse<Page<WalletTransactionResponse>>> getTransactions(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC, size = 20) Pageable pageable) {
        Page<WalletTransactionResponse> response = walletService.getTransactions(principal.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "Transaction history retrieved successfully"));
    }
}
