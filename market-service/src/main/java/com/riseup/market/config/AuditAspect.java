package com.riseup.market.config;

import com.riseup.backend.audit.annotation.Audit;
import com.riseup.backend.audit.domain.AuditActionType;
import com.riseup.backend.audit.domain.AuditModule;
import com.riseup.backend.audit.domain.AuditStatus;
import com.riseup.backend.audit.domain.ExecutionCategory;
import com.riseup.backend.kafka.event.AuditEvent;
import com.riseup.market.security.UserPrincipal;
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
                    exceptionThrown
            );
        }
    }

    private void publishAuditEvent(
            UUID userId, String email, AuditActionType action, String description,
            String ipAddress, String browser, String os, String deviceName,
            String requestId, String endpoint, String httpMethod, long duration,
            ExecutionCategory category, String entityType, Throwable exception) {

        AuditStatus status = (exception == null) ? AuditStatus.SUCCESS : AuditStatus.FAILED;
        String failureReason = (exception != null) ? exception.getMessage() : null;

        AuditEvent event = AuditEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType("audit-events")
                .timestamp(Instant.now())
                .userId(userId)
                .actionType(action)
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
                .module(AuditModule.WATCHLIST)
                .build();

        try {
            kafkaTemplate.send("audit-events", event.getEventId(), event);
            log.info("Published audit event asynchronously to Kafka: {}", event.getEventId());
        } catch (Exception e) {
            log.error("Failed to publish audit event for request: {}", requestId, e);
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    private String parseBrowser(String userAgent) {
        if (userAgent == null) return "Unknown";
        if (userAgent.contains("Chrome")) return "Chrome";
        if (userAgent.contains("Firefox")) return "Firefox";
        if (userAgent.contains("Safari") && !userAgent.contains("Chrome")) return "Safari";
        if (userAgent.contains("Edge")) return "Edge";
        return "Other";
    }

    private String parseOS(String userAgent) {
        if (userAgent == null) return "Unknown";
        if (userAgent.contains("Windows")) return "Windows";
        if (userAgent.contains("Mac")) return "MacOS";
        if (userAgent.contains("Linux")) return "Linux";
        if (userAgent.contains("Android")) return "Android";
        if (userAgent.contains("iPhone") || userAgent.contains("iPad")) return "iOS";
        return "Other";
    }
}
