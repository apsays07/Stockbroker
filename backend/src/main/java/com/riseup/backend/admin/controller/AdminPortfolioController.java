package com.riseup.backend.admin.controller;

import com.riseup.backend.admin.dto.AdminPortfolioResponse;
import com.riseup.backend.admin.service.AdminPortfolioService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/api/admin/portfolios")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Panel", description = "Endpoints for platform administration and analytics")
public class AdminPortfolioController {

    private final AdminPortfolioService adminPortfolioService;

    public AdminPortfolioController(AdminPortfolioService adminPortfolioService) {
        this.adminPortfolioService = adminPortfolioService;
    }

    @GetMapping
    @Operation(summary = "Get Portfolios Overview", description = "Retrieves a paginated list of all portfolios, showing total invested values and current values (Admin only)")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Portfolios list successfully retrieved"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied / admin role required")
    })
    public ResponseEntity<Page<AdminPortfolioResponse>> getPortfoliosOverview(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id,desc") String sort) {

        String[] parts = sort.split(",");
        String property = parts[0];
        Sort.Direction direction = Sort.Direction.DESC;
        if (parts.length > 1 && "asc".equalsIgnoreCase(parts[1])) {
            direction = Sort.Direction.ASC;
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, property));
        return ResponseEntity.ok(adminPortfolioService.getPortfoliosOverview(pageable));
    }
}
