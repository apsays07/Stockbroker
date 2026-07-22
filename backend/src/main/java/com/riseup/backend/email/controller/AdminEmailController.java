package com.riseup.backend.email.controller;

import com.riseup.backend.auth.domain.User;
import com.riseup.backend.auth.repository.UserRepository;
import com.riseup.backend.core.dto.ApiResponse;
import com.riseup.backend.core.exception.ResourceNotFoundException;
import com.riseup.backend.email.domain.EmailLog;
import com.riseup.backend.email.domain.EmailStatus;
import com.riseup.backend.email.dto.EmailLogResponse;
import com.riseup.backend.email.dto.EmailStatisticsResponse;
import com.riseup.backend.email.repository.EmailLogRepository;
import com.riseup.backend.email.service.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/email")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Email Management", description = "Administrative endpoints for monitoring and testing emails")
public class AdminEmailController {

    private final EmailLogRepository emailLogRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public AdminEmailController(
            EmailLogRepository emailLogRepository,
            UserRepository userRepository,
            EmailService emailService) {
        this.emailLogRepository = emailLogRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    private EmailLogResponse toResponse(EmailLog log) {
        return new EmailLogResponse(
                log.getId(),
                log.getRecipientEmail(),
                log.getSubject(),
                log.getTemplateName(),
                log.getEmailType().name(),
                log.getStatus().name(),
                log.getDurationMs(),
                log.getRetryCount(),
                log.getFailureReason(),
                log.getSentAt()
        );
    }

    @GetMapping("/logs")
    @Operation(summary = "Get Email Logs", description = "Retrieves a paginated list of all outbound email logs")
    public ResponseEntity<ApiResponse<Page<EmailLogResponse>>> getEmailLogs(Pageable pageable) {
        Page<EmailLogResponse> logs = emailLogRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(this::toResponse);
        return ResponseEntity.ok(ApiResponse.success(logs, "Email logs retrieved successfully"));
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get Email Statistics", description = "Retrieves outbound delivery status statistics and metrics")
    public ResponseEntity<ApiResponse<EmailStatisticsResponse>> getStatistics() {
        long sent = emailLogRepository.countByStatus(EmailStatus.SENT);
        long failed = emailLogRepository.countByStatus(EmailStatus.FAILED);
        long pending = emailLogRepository.countByStatus(EmailStatus.PENDING);
        long retries = emailLogRepository.countByRetryCountGreaterThan(0);
        Double avgTime = emailLogRepository.getAverageSendTime();

        EmailStatisticsResponse stats = new EmailStatisticsResponse(
                sent,
                failed,
                pending,
                retries,
                avgTime != null ? avgTime : 0.0
        );

        return ResponseEntity.ok(ApiResponse.success(stats, "Email statistics retrieved successfully"));
    }

    @PostMapping("/test")
    @Operation(summary = "Send Test Verification Email", description = "Triggers a mock email verification send to a target address to test mail infrastructure")
    public ResponseEntity<ApiResponse<Void>> sendTestEmail(@RequestParam String email) {
        User user = userRepository.findByEmailAndDeletedFalse(email)
                .orElseThrow(() -> new ResourceNotFoundException("User with email " + email + " not found"));

        emailService.sendVerificationEmail(user, "999999");
        return ResponseEntity.ok(ApiResponse.emptySuccess("Test verification email triggered successfully"));
    }

    @GetMapping("/test-mail")
    @Operation(summary = "Simple SMTP Test Mail", description = "Sends a simple direct test email to check SMTP connectivity")
    public String testMail() throws Exception {
        emailService.sendEmail();
        return "Mail Sent";
    }
}
