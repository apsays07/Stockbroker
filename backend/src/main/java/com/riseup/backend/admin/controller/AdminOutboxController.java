package com.riseup.backend.admin.controller;

import com.riseup.backend.core.dto.ApiResponse;
import com.riseup.backend.kafka.domain.OutboxEvent;
import com.riseup.backend.kafka.service.OutboxService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/outbox")
@Tag(name = "Admin Outbox Management", description = "Endpoints for managing the transactional outbox queue and event publishing recovery")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Slf4j
public class AdminOutboxController {

    private final OutboxService outboxService;

    @GetMapping
    @Operation(summary = "Get All Outbox Events", description = "Retrieves a listing of all outbox events stored in the database")
    public ResponseEntity<ApiResponse<List<OutboxEvent>>> getAllEvents() {
        log.info("Admin request to fetch all outbox events");
        List<OutboxEvent> events = outboxService.getAllEvents();
        return ResponseEntity.ok(ApiResponse.success(events, "All outbox events retrieved successfully."));
    }

    @GetMapping("/pending")
    @Operation(summary = "Get Pending Outbox Events", description = "Retrieves all outbox events currently in PENDING state")
    public ResponseEntity<ApiResponse<List<OutboxEvent>>> getPendingEvents() {
        log.info("Admin request to fetch pending outbox events");
        List<OutboxEvent> events = outboxService.getPendingEvents();
        return ResponseEntity.ok(ApiResponse.success(events, "Pending outbox events retrieved successfully."));
    }

    @GetMapping("/failed")
    @Operation(summary = "Get Failed Outbox Events", description = "Retrieves all outbox events currently in FAILED state")
    public ResponseEntity<ApiResponse<List<OutboxEvent>>> getFailedEvents() {
        log.info("Admin request to fetch failed outbox events");
        List<OutboxEvent> events = outboxService.getFailedEvents();
        return ResponseEntity.ok(ApiResponse.success(events, "Failed outbox events retrieved successfully."));
    }

    @PostMapping("/retry/{id}")
    @Operation(summary = "Retry Specific Failed Event", description = "Queues a specific failed outbox event for immediate retry processing")
    public ResponseEntity<ApiResponse<Void>> retryEvent(@PathVariable("id") UUID id) {
        log.info("Admin request to retry outbox event ID={}", id);
        outboxService.retryEvent(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Event queued for retry successfully."));
    }

    @PostMapping("/republish/{id}")
    @Operation(summary = "Force Republish Outbox Event", description = "Resets and forces republishing of a specific outbox event regardless of current status")
    public ResponseEntity<ApiResponse<Void>> republishEvent(@PathVariable("id") UUID id) {
        log.info("Admin request to republish outbox event ID={}", id);
        outboxService.republishEvent(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Event reset to PENDING status for republishing."));
    }

    @PostMapping("/retry-all-failed")
    @Operation(summary = "Retry All Failed Events", description = "Resets retry count and queues all failed outbox events for immediate processing")
    public ResponseEntity<ApiResponse<Void>> retryAllFailed() {
        log.info("Admin request to retry all failed outbox events");
        outboxService.retryAllFailedEvents();
        return ResponseEntity.ok(ApiResponse.success(null, "All failed events reset and queued for retry."));
    }
}
