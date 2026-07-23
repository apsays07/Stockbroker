package com.riseup.report.controller;

import com.riseup.report.dto.TemplateRequest;
import com.riseup.report.entity.ReportTemplate;
import com.riseup.report.entity.enums.TemplateStatus;
import com.riseup.report.repository.ReportTemplateRepository;
import com.riseup.report.security.UserPrincipal;
import com.riseup.report.service.ReportService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/reports")
@PreAuthorize("hasRole('ADMIN')")
@Slf4j
public class ReportAdminController {

    private final ReportService reportService;
    private final ReportTemplateRepository templateRepository;

    public ReportAdminController(ReportService reportService, ReportTemplateRepository templateRepository) {
        this.reportService = reportService;
        this.templateRepository = templateRepository;
    }

    @PostMapping("/{id}/replay")
    public ResponseEntity<Void> replayDeadLetterJob(@PathVariable("id") String id) {
        log.info("Admin replaying dead-letter job id={}", id);
        reportService.replayDeadLetterJob(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/restore")
    public ResponseEntity<Void> restoreArchivedReport(
            @PathVariable("id") String id,
            @AuthenticationPrincipal UserPrincipal principal) {
        log.info("Admin requesting Glacier restoration for report id={}", id);
        reportService.restoreArchivedReport(id, principal.getUsername());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/templates")
    public ResponseEntity<ReportTemplate> createTemplate(@Valid @RequestBody TemplateRequest request) {
        ReportTemplate template = ReportTemplate.builder()
                .templateKey(request.getTemplateKey())
                .locale(request.getLocale())
                .headerLogoUri(request.getHeaderLogoUri())
                .watermarkText(request.getWatermarkText())
                .status(TemplateStatus.DRAFT)
                .build();
        return ResponseEntity.ok(templateRepository.save(template));
    }

    @PostMapping("/templates/{id}/approve")
    public ResponseEntity<ReportTemplate> approveTemplate(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        ReportTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Template not found: " + id));

        template.setStatus(TemplateStatus.PUBLISHED);
        template.setApprovedBy(principal.getUsername());
        return ResponseEntity.ok(templateRepository.save(template));
    }
}
