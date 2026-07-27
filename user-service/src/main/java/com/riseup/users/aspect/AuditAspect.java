package com.riseup.users.aspect;

import com.riseup.backend.audit.annotation.Audit;
import com.riseup.backend.audit.domain.AuditActionType;
import com.riseup.backend.audit.domain.AuditModule;
import com.riseup.backend.audit.domain.AuditStatus;
import com.riseup.backend.audit.domain.ExecutionCategory;
import com.riseup.backend.kafka.event.AuditEvent;
import com.riseup.users.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.MDC;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Instant;
import java.util.UUID;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditAspect {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Around("@annotation(auditAnnotation)")
    public Object auditMethod(ProceedingJoinPoint joinPoint, Audit auditAnnotation) throws Throwable {
        long startTime = System.currentTimeMillis();

        String requestId = MDC.get("requestId");
        if (requestId == null || requestId.isBlank()) {
            requestId = "REQ-" + UUID.randomUUID().toString().substring(0, 8);
            MDC.put("requestId", requestId);
        }

        UUID userId = null;
        String email = "SYSTEM";
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && authentication.getPrincipal() instanceof UserPrincipal principal) {
            userId = principal.getId();
            email = principal.getUsername();
        }

        String endpoint = "N/A";
        String httpMethod = "N/A";
        String ipAddress = "127.0.0.1";
        String browser = "Unknown";
        String os = "Unknown";
        String deviceName = "Unknown";

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            endpoint = request.getRequestURI();
            httpMethod = request.getMethod();
            ipAddress = getClientIp(request);
            String userAgent = request.getHeader("User-Agent");
            if (userAgent != null) {
                browser = parseBrowser(userAgent);
                os = parseOS(userAgent);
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
            long duration = System.currentTimeMillis() - startTime;
            ExecutionCategory category = ExecutionCategory.NORMAL;
            if (duration < 100) {
                category = ExecutionCategory.FAST;
            } else if (duration > 500) {
                category = ExecutionCategory.SLOW;
            }
            publishAuditEvent(
                    userId,
                    email,
                    auditAnnotation.action(),
                    auditAnnotation.description(),
                    ipAddress,
                    browser,
                    os,
                    deviceName,
                    requestId,
                    endpoint,
                    httpMethod,
                    duration,
                    category,
                    auditAnnotation.entity(),
                    exceptionThrown == null ? AuditStatus.SUCCESS : AuditStatus.FAILED,
                    exceptionThrown == null ? null : exceptionThrown.getMessage()
            );
        }
    }

    private void publishAuditEvent(
            UUID userId, String email, AuditActionType actionType, String description,
            String ipAddress, String browser, String os, String deviceName,
            String requestId, String endpoint, String httpMethod, long duration,
            ExecutionCategory category, String entityType, AuditStatus status, String failureReason) {
        
        AuditEvent event = AuditEvent.builder()
                .userId(userId)
                .email(email)
                .eventType("audit.log")
                .actionType(actionType)
                .details(description)
                .description(description)
                .ipAddress(ipAddress)
                .browser(browser)
                .operatingSystem(os)
                .deviceName(deviceName)
                .requestId(requestId)
                .endpoint(endpoint)
                .httpMethod(httpMethod)
                .executionTimeMs(duration)
                .executionCategory(category)
                .entityType(entityType)
                .status(status)
                .failureReason(failureReason)
                .httpStatus(status == AuditStatus.SUCCESS ? 200 : 500)
                .module(AuditModule.ADMIN)
                .build();
        
        try {
            kafkaTemplate.send("audit-events", event.getEventId(), event);
            log.debug("Published audit event: id={}, action={}", event.getEventId(), actionType);
        } catch (Exception e) {
            log.error("Failed to publish audit event for action: {}", actionType, e);
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0];
    }

    private String parseBrowser(String ua) {
        if (ua.contains("Chrome")) return "Chrome";
        if (ua.contains("Firefox")) return "Firefox";
        if (ua.contains("Safari")) return "Safari";
        return "Unknown";
    }

    private String parseOS(String ua) {
        if (ua.contains("Windows")) return "Windows";
        if (ua.contains("Mac")) return "macOS";
        if (ua.contains("Linux")) return "Linux";
        return "Unknown";
    }
}
