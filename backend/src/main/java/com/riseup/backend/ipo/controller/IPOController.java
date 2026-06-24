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

@RestController
@RequestMapping("/api/v1/ipo")
public class IPOController {

    private final IPOService ipoService;

    public IPOController(IPOService ipoService) {
        this.ipoService = ipoService;
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<IPOResponse>>> getActiveIPOs() {
        return ResponseEntity.ok(ApiResponse.success(List.of(), "Active IPO list retrieved"));
    }

    @PostMapping("/subscribe")
    public ResponseEntity<ApiResponse<IPOSubscriptionResponse>> subscribe(
            @RequestParam UUID userId,
            @RequestParam UUID ipoId,
            @RequestParam int shares,
            @RequestParam BigDecimal price) {
        return ResponseEntity.ok(ApiResponse.success(null, "Subscribed to IPO successfully"));
    }
}
