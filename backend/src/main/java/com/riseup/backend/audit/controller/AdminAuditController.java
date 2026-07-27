package com.riseup.backend.audit.controller;

import com.riseup.backend.audit.dto.AuditFilterRequest;
import com.riseup.backend.audit.dto.AuditLogResponse;
import com.riseup.backend.audit.dto.AuditStatisticsResponse;
import com.riseup.backend.audit.service.AuditService;
import com.riseup.backend.core.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/audit")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Audit", description = "Endpoints for administrator audit log search, statistics, and reporting exports")
public class AdminAuditController {

    private final AuditService auditService;

    public AdminAuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping
    @Operation(summary = "Search Audit Logs", description = "Search and filter platform audit logs with pagination")
    public ResponseEntity<ApiResponse<Page<AuditLogResponse>>> searchAuditLogs(
            AuditFilterRequest filter,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<AuditLogResponse> logs = auditService.search(filter, pageable);
        return ResponseEntity.ok(ApiResponse.success(logs, "Audit logs retrieved successfully"));
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get Audit Statistics", description = "Get overview dashboard analytics metrics")
    public ResponseEntity<ApiResponse<AuditStatisticsResponse>> getStatistics() {
        AuditStatisticsResponse statistics = auditService.getStatistics();
        return ResponseEntity.ok(ApiResponse.success(statistics, "Audit statistics retrieved successfully"));
    }

    @GetMapping("/export/csv")
    @Operation(summary = "Export Logs CSV", description = "Stream matching audit logs in CSV format")
    public ResponseEntity<Resource> exportCsv(AuditFilterRequest filter) {
        byte[] data = auditService.exportCsv(filter);
        ByteArrayResource resource = new ByteArrayResource(data);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"audit_logs.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .contentLength(data.length)
                .body(resource);
    }

    @GetMapping("/export/pdf")
    @Operation(summary = "Export Logs PDF", description = "Stream matching audit logs in landscape PDF format")
    public ResponseEntity<Resource> exportPdf(AuditFilterRequest filter) {
        byte[] data = auditService.exportPdf(filter);
        ByteArrayResource resource = new ByteArrayResource(data);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"audit_logs.pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(data.length)
                .body(resource);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Audit Log Detail", description = "Retrieve specific details of a single audit log")
    public ResponseEntity<ApiResponse<AuditLogResponse>> getAuditLog(@PathVariable Long id) {
        AuditLogResponse details = auditService.getById(id);
        return ResponseEntity.ok(ApiResponse.success(details, "Audit log details retrieved successfully"));
    }
}
