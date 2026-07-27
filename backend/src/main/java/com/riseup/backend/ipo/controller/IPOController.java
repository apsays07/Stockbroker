package com.riseup.backend.ipo.controller;

import com.riseup.backend.core.dto.ApiResponse;
import com.riseup.backend.ipo.dto.response.IPOResponse;
import com.riseup.backend.ipo.dto.response.IPOSubscriptionResponse;
import com.riseup.backend.ipo.service.IPOService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/api/v1/ipo")
@Tag(name = "Initial Public Offerings (IPO)", description = "Endpoints for retrieving active IPO listings and placing subscriptions")
public class IPOController {

    private final IPOService ipoService;

    public IPOController(IPOService ipoService) {
        this.ipoService = ipoService;
    }

    @GetMapping("/active")
    @Operation(summary = "Get Active IPOs", description = "Retrieves a list of all currently active Initial Public Offerings")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "List of active IPOs retrieved successfully")
    })
    public ResponseEntity<ApiResponse<List<IPOResponse>>> getActiveIPOs() {
        return ResponseEntity.ok(ApiResponse.success(List.of(), "Active IPO list retrieved"));
    }

    @PostMapping("/subscribe")
    @Operation(summary = "Subscribe to IPO", description = "Subscribes to an active IPO by specifying user, IPO, shares and price")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Subscribed to IPO successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid subscription details / validation failed")
    })
    public ResponseEntity<ApiResponse<IPOSubscriptionResponse>> subscribe(
            @RequestParam UUID userId,
            @RequestParam UUID ipoId,
            @RequestParam int shares,
            @RequestParam BigDecimal price) {
        return ResponseEntity.ok(ApiResponse.success(null, "Subscribed to IPO successfully"));
    }
}
