package com.riseup.auth.security.aspect;

import com.riseup.auth.domain.User;
import com.riseup.auth.repository.UserRepository;
import com.riseup.auth.service.OutboxService;
import com.riseup.backend.auth.util.UserAgentParser;
import com.riseup.backend.auth.dto.response.DeviceInfoResponse;
import com.riseup.auth.security.model.UserPrincipal;
import com.riseup.backend.audit.annotation.Audit;
import com.riseup.backend.audit.domain.AuditActionType;
import com.riseup.backend.audit.domain.AuditModule;
import com.riseup.backend.audit.domain.AuditStatus;
import com.riseup.backend.audit.domain.ExecutionCategory;
import com.riseup.backend.kafka.event.AuditEvent;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.UUID;

@Aspect
@Component
public class AuditAspect {

    private final OutboxService outboxService;
    private final UserRepository userRepository;
    private final UserAgentParser userAgentParser;

    public AuditAspect(
            OutboxService outboxService,
            UserRepository userRepository,
            UserAgentParser userAgentParser) {
        this.outboxService = outboxService;
        this.userRepository = userRepository;
        this.userAgentParser = userAgentParser;
    }

    @Around("@annotation(auditAnnotation)")
    public Object auditMethod(ProceedingJoinPoint joinPoint, Audit auditAnnotation) throws Throwable {
        long startTime = System.currentTimeMillis();

        String requestId = MDC.get("requestId");
        if (requestId == null || requestId.isBlank()) {
            requestId = "BG-" + UUID.randomUUID().toString().substring(0, 8);
            MDC.put("requestId", requestId);
        }

        User currentUser = null;
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && authentication.getPrincipal() instanceof UserPrincipal principal) {
            currentUser = userRepository.findById(principal.getId()).orElse(null);
        }

        String endpoint = "N/A";
        String httpMethod = "N/A";
        String ipAddress = "127.0.0.1";
        String browser = "Unknown";
        String os = "Unknown";
        String deviceName = "Unknown";
        String userAgentHeader = null;

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            endpoint = request.getRequestURI();
            httpMethod = request.getMethod();
            ipAddress = getClientIp(request);
            userAgentHeader = request.getHeader("User-Agent");
            if (userAgentHeader != null) {
                DeviceInfoResponse info = userAgentParser.parse(userAgentHeader);
                browser = info.browser();
                os = info.operatingSystem();
                deviceName = info.deviceName();
            }
        }

        Object result = null;
        Throwable exceptionThrown = null;

        try {
            result = joinPoint.proceed();
            return result;
        } catch (Throwable t) {
            exceptionThrown = t;
            throw t;
        } finally {
            long executionTime = System.currentTimeMillis() - startTime;
            ExecutionCategory category = executionTime > 1000 ? ExecutionCategory.SLOW :
                                         executionTime > 500 ? ExecutionCategory.NORMAL : ExecutionCategory.FAST;

            AuditEvent event = AuditEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .eventType("audit.log")
                    .timestamp(java.time.Instant.now())
                    .userId(currentUser != null ? currentUser.getId() : null)
                    .email(currentUser != null ? currentUser.getEmail() : null)
                    .actionType(auditAnnotation.action())
                    .description(auditAnnotation.description().isBlank() ? auditAnnotation.action().name() : auditAnnotation.description())
                    .ipAddress(ipAddress)
                    .browser(browser)
                    .operatingSystem(os)
                    .deviceName(deviceName)
                    .requestId(requestId)
                    .endpoint(endpoint)
                    .httpMethod(httpMethod)
                    .executionTimeMs(executionTime)
                    .executionCategory(category)
                    .entityType(auditAnnotation.entity().isBlank() ? "SYSTEM" : auditAnnotation.entity())
                    .status(exceptionThrown == null ? AuditStatus.SUCCESS : AuditStatus.FAILED)
                    .failureReason(exceptionThrown != null ? exceptionThrown.getMessage() : null)
                    .module(AuditModule.AUTH)
                    .build();

            try {
                outboxService.createOutboxEvent(event);
            } catch (Exception ex) {
                // Do not throw to disrupt primary business transactions
            }
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0].trim();
    }
}
