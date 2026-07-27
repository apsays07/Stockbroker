package com.riseup.report.controller;

import com.riseup.report.dto.ReportDownloadResponse;
import com.riseup.report.dto.ReportJobResponse;
import com.riseup.report.dto.ReportRequest;
import com.riseup.report.dto.ReportResponse;
import com.riseup.report.security.UserPrincipal;
import com.riseup.report.service.ReportService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reports")
@Slf4j
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping
    public ResponseEntity<ReportJobResponse> submitReportJob(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ReportRequest request) {

        log.info("User {} submitting report job: type={}, format={}", principal.getId(), request.getReportType(), request.getFormat());
        ReportJobResponse response = reportService.submitReportJob(
                principal.getId(),
                request.getReportType(),
                request.getFormat(),
                request.getPriority()
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<ReportResponse>> getUserReports(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<ReportResponse> history = reportService.getReportHistoryForUser(principal.getId(), pageable);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReportResponse> getReportById(@PathVariable("id") String id) {
        return ResponseEntity.ok(reportService.getReportById(id));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<ReportDownloadResponse> getDownloadLink(
            @PathVariable("id") String id,
            @AuthenticationPrincipal UserPrincipal principal,
            HttpServletRequest servletRequest) {

        String clientIp = servletRequest.getRemoteAddr();
        String userAgent = servletRequest.getHeader("User-Agent");

        ReportDownloadResponse download = reportService.generateDownloadLink(id, principal.getUsername(), clientIp, userAgent);
        return ResponseEntity.ok(download);
    }

    @DeleteMapping("/jobs/{id}")
    public ResponseEntity<Void> cancelJob(
            @PathVariable("id") String id,
            @AuthenticationPrincipal UserPrincipal principal) {

        reportService.cancelJob(id, principal.getId());
        return ResponseEntity.noContent().build();
    }
}
