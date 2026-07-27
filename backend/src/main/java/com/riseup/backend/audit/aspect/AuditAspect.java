package com.riseup.backend.audit.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.backend.audit.annotation.Audit;
import com.riseup.backend.audit.domain.AuditActionType;
import com.riseup.backend.audit.domain.AuditModule;
import com.riseup.backend.audit.domain.AuditStatus;
import com.riseup.backend.audit.domain.ExecutionCategory;
import com.riseup.backend.audit.service.AuditService;
import com.riseup.backend.auth.domain.User;
import com.riseup.backend.auth.repository.UserRepository;
import com.riseup.backend.auth.util.UserAgentParser;
import com.riseup.backend.auth.dto.response.DeviceInfoResponse;
import com.riseup.backend.security.model.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Instant;
import java.util.UUID;

@Aspect
@Component
public class AuditAspect {

    private final AuditService auditService;
    private final UserRepository userRepository;
    private final UserAgentParser userAgentParser;
    private final ObjectMapper objectMapper;

    public AuditAspect(
            AuditService auditService,
            UserRepository userRepository,
            UserAgentParser userAgentParser,
            ObjectMapper objectMapper) {
        this.auditService = auditService;
        this.userRepository = userRepository;
        this.userAgentParser = userAgentParser;
        this.objectMapper = objectMapper;
    }

    @Around("@annotation(auditAnnotation)")
    public Object auditMethod(ProceedingJoinPoint joinPoint, Audit auditAnnotation) throws Throwable {
        long startTime = System.currentTimeMillis();

        // 1. Resolve trace ID for background/scheduled tasks or HTTP requests
        String requestId = MDC.get("requestId");
        if (requestId == null || requestId.isBlank()) {
            requestId = "BG-" + UUID.randomUUID().toString().substring(0, 8);
            MDC.put("requestId", requestId);
        }

        // 2. Identify authenticated user
        User currentUser = null;
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && authentication.getPrincipal() instanceof UserPrincipal principal) {
            currentUser = userRepository.findById(principal.getId()).orElse(null);
        }

        // 3. Resolve HTTP details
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
            long duration = System.currentTimeMillis() - startTime;

            // 4. Calculate execution category
            ExecutionCategory executionCategory = ExecutionCategory.NORMAL;
            if (duration < 100) {
                executionCategory = ExecutionCategory.FAST;
            } else if (duration > 500) {
                executionCategory = ExecutionCategory.SLOW;
            }

            // 5. Determine success / failure status & http status code
            AuditStatus status = AuditStatus.SUCCESS;
            int httpStatus = 200;
            String failureReason = null;

            if (exceptionThrown != null) {
                status = AuditStatus.FAILED;
                failureReason = exceptionThrown.getMessage() != null ? exceptionThrown.getMessage() : exceptionThrown.getClass().getSimpleName();
                httpStatus = resolveHttpStatusForException(exceptionThrown);
            } else if (attributes != null && attributes.getResponse() != null) {
                httpStatus = attributes.getResponse().getStatus();
            }

            // 6. Map to target module dynamically
            AuditModule module = getModule(auditAnnotation.action());

            // 7. Resolve entity ID & selectively store old/new values
            String entityId = resolveEntityId(joinPoint.getArgs(), result);
            String newValue = null;
            String oldValue = null;

            if (shouldStorePayload(auditAnnotation.action())) {
                newValue = serializeArgs(joinPoint.getArgs());
                if (result != null && exceptionThrown == null) {
                    try {
                        oldValue = truncateAndMask(objectMapper.writeValueAsString(result));
                    } catch (Exception ignored) {}
                }
            }

            // 8. Log asynchronously
            try {
                String description = auditAnnotation.description();
                if (description == null || description.isBlank()) {
                    description = auditAnnotation.action().name() + " executed";
                }

                if (status == AuditStatus.SUCCESS) {
                    auditService.logSuccess(
                            currentUser,
                            auditAnnotation.action(),
                            description,
                            ipAddress,
                            browser,
                            os,
                            deviceName,
                            requestId,
                            endpoint,
                            httpMethod,
                            duration,
                            executionCategory,
                            auditAnnotation.entity(),
                            entityId,
                            oldValue,
                            newValue,
                            httpStatus,
                            module
                    );
                } else {
                    auditService.logFailure(
                            currentUser,
                            auditAnnotation.action(),
                            description,
                            ipAddress,
                            browser,
                            os,
                            deviceName,
                            requestId,
                            endpoint,
                            httpMethod,
                            duration,
                            executionCategory,
                            auditAnnotation.entity(),
                            entityId,
                            oldValue,
                            newValue,
                            failureReason,
                            httpStatus,
                            module
                    );
                }
            } catch (Exception e) {
                // Ensure audit logging failures NEVER interrupt business operations
                // Write to system error log only
                System.err.println("CRITICAL: Failed to write audit log: " + e.getMessage());
            }
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null || xfHeader.isBlank()) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0].trim();
    }

    private int resolveHttpStatusForException(Throwable ex) {
        String exName = ex.getClass().getName();
        if (exName.contains("AccessDeniedException")) {
            return 403;
        } else if (exName.contains("InvalidCredentialsException") ||
                   exName.contains("TokenExpiredException") ||
                   exName.contains("TokenValidationException")) {
            return 401;
        } else if (ex instanceof IllegalArgumentException || ex instanceof IllegalStateException) {
            return 400;
        }
        return 500;
    }

    private AuditModule getModule(AuditActionType action) {
        return switch (action) {
            case LOGIN, LOGOUT, LOGOUT_ALL, TOKEN_REFRESH, PASSWORD_CHANGED, PASSWORD_RESET -> AuditModule.AUTH;
            case ORDER_PLACED, ORDER_CANCELLED, ORDER_MODIFIED -> AuditModule.ORDERS;
            case WALLET_DEPOSIT, WALLET_WITHDRAW -> AuditModule.WALLET;
            case PORTFOLIO_UPDATED -> AuditModule.PORTFOLIO;
            case WATCHLIST_ADD, WATCHLIST_REMOVE -> AuditModule.WATCHLIST;
            case ALERT_CREATED, ALERT_DELETED -> AuditModule.NOTIFICATION;
            case USER_SUSPENDED, USER_ACTIVATED, USER_ROLE_CHANGED, SESSION_REVOKED -> AuditModule.ADMIN;
            default -> AuditModule.SYSTEM;
        };
    }

    private boolean shouldStorePayload(AuditActionType action) {
        return switch (action) {
            case ORDER_PLACED, ORDER_CANCELLED, ORDER_MODIFIED,
                 WALLET_DEPOSIT, WALLET_WITHDRAW, PORTFOLIO_UPDATED,
                 USER_SUSPENDED, USER_ACTIVATED, USER_ROLE_CHANGED, SESSION_REVOKED -> true;
            default -> false;
        };
    }

    private String resolveEntityId(Object[] args, Object returnValue) {
        if (args != null) {
            for (Object arg : args) {
                if (arg instanceof UUID || arg instanceof Long) {
                    return arg.toString();
                }
            }
        }
        if (returnValue != null) {
            try {
                java.lang.reflect.Method getId = returnValue.getClass().getMethod("getId");
                Object idVal = getId.invoke(returnValue);
                if (idVal != null) return idVal.toString();
            } catch (Exception ignored) {}
            try {
                java.lang.reflect.Method id = returnValue.getClass().getMethod("id");
                Object idVal = id.invoke(returnValue);
                if (idVal != null) return idVal.toString();
            } catch (Exception ignored) {}
        }
        return null;
    }

    private String serializeArgs(Object[] args) {
        if (args == null || args.length == 0) return null;
        try {
            for (Object arg : args) {
                if (arg != null && isSerializablePayload(arg)) {
                    String json = objectMapper.writeValueAsString(arg);
                    return truncateAndMask(json);
                }
            }
        } catch (Exception e) {
            return truncateAndMask(java.util.Arrays.toString(args));
        }
        return null;
    }

    private boolean isSerializablePayload(Object arg) {
        String name = arg.getClass().getName();
        return !name.startsWith("jakarta.servlet") &&
               !name.startsWith("org.springframework.security") &&
               !name.startsWith("org.springframework.validation") &&
               !name.startsWith("org.springframework.ui") &&
               !name.startsWith("java.io") &&
               !name.startsWith("java.security");
    }

    private String truncateAndMask(String json) {
        if (json == null) return null;
        String masked = json.replaceAll("(?i)\"(password|token|refreshToken|otp|securityAnswer|passwordHash|accessToken|newPassword|oldPassword)\"\\s*:\\s*\"[^\"]*\"", "\"$1\":\"[MASKED]\"");
        if (masked.length() > 4000) {
            return masked.substring(0, 4000) + "... [TRUNCATED]";
        }
        return masked;
    }
}
