package com.riseup.backend.reports.controller;

import com.riseup.backend.reports.service.ReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.InputStream;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/pnl")
    public ResponseEntity<StreamingResponseBody> getPnLReport(@RequestParam UUID userId) {
        StreamingResponseBody responseBody = outputStream -> {
            InputStream reportStream = reportService.generatePnLReport(userId);
            if (reportStream != null) {
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = reportStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
            }
        };

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=pnl_report_" + userId + ".pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(responseBody);
    }
}
