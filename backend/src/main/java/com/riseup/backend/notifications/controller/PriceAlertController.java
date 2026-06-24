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

@RestController
@RequestMapping("/api/alerts")
public class PriceAlertController {

    private final PriceAlertService priceAlertService;

    public PriceAlertController(PriceAlertService priceAlertService) {
        this.priceAlertService = priceAlertService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PriceAlertResponse>> createAlert(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreatePriceAlertRequest request) {
        PriceAlertResponse response = priceAlertService.createAlert(principal.getId(), request);
        return ResponseEntity.ok(ApiResponse.success(response, "Price alert created successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<PriceAlertResponse>>> getAlerts(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<PriceAlertResponse> response = priceAlertService.getAlerts(principal.getId(), pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "Price alerts retrieved successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAlert(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable("id") Long id) {
        priceAlertService.deleteAlert(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.emptySuccess("Price alert deleted successfully"));
    }
}
