package com.riseup.backend.notifications.controller;

import com.riseup.backend.core.dto.ApiResponse;
import com.riseup.backend.notifications.dto.request.CreatePriceAlertRequest;
import com.riseup.backend.notifications.dto.response.PriceAlertResponse;
import com.riseup.backend.notifications.service.PriceAlertService;
import com.riseup.backend.security.model.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/api/alerts")
@Tag(name = "Price Alerts", description = "Endpoints for creating and managing user-defined stock price alerts")
public class PriceAlertController {

    private final PriceAlertService priceAlertService;

    public PriceAlertController(PriceAlertService priceAlertService) {
        this.priceAlertService = priceAlertService;
    }

    @PostMapping
    @Operation(summary = "Create Price Alert", description = "Creates a new alert trigger when a stock crosses a target price threshold")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Price alert successfully created"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input data / validation failed"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User is not authenticated")
    })
    public ResponseEntity<ApiResponse<PriceAlertResponse>> createAlert(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreatePriceAlertRequest request) {
        PriceAlertResponse response = priceAlertService.createAlert(principal.getId(), request);
        return ResponseEntity.ok(ApiResponse.success(response, "Price alert created successfully"));
    }

    @GetMapping
    @Operation(summary = "Get Price Alerts", description = "Retrieves a paginated list of all active price alerts for the user")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "List of active price alerts retrieved successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User is not authenticated")
    })
    public ResponseEntity<ApiResponse<Page<PriceAlertResponse>>> getAlerts(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<PriceAlertResponse> response = priceAlertService.getAlerts(principal.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "Price alerts retrieved successfully"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete Price Alert", description = "Removes a specific price alert by its ID")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Price alert successfully deleted"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "User is not authenticated"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Price alert not found")
    })
    public ResponseEntity<ApiResponse<Void>> deleteAlert(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable("id") Long id) {
        priceAlertService.deleteAlert(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.emptySuccess("Price alert deleted successfully"));
    }
}
