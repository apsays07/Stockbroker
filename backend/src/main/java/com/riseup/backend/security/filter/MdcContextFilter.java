package com.riseup.backend.security.filter;

import com.riseup.backend.core.util.LogMasker;
import com.riseup.backend.security.model.UserPrincipal;
import io.micrometer.tracing.Tracer;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class MdcContextFilter extends OncePerRequestFilter {

    private final Tracer tracer;

    public MdcContextFilter(Tracer tracer) {
        this.tracer = tracer;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        // 1. Populate trace information
        if (tracer != null && tracer.currentSpan() != null) {
            MDC.put("traceId", LogMasker.maskMdcValue(tracer.currentSpan().context().traceId()));
            MDC.put("spanId", LogMasker.maskMdcValue(tracer.currentSpan().context().spanId()));
        }

        // 2. Populate correlation ID from request header
        String correlationId = request.getHeader("X-Correlation-ID");
        if (correlationId != null && !correlationId.isBlank()) {
            String maskedCorrelationId = LogMasker.maskMdcValue(correlationId);
            MDC.put("correlationId", maskedCorrelationId);
            MDC.put("requestId", maskedCorrelationId);
        }

        // 3. Populate HTTP Request metadata
        MDC.put("method", LogMasker.maskMdcValue(request.getMethod()));
        MDC.put("uri", LogMasker.maskMdcValue(request.getRequestURI()));

        // 4. Populate User information from SecurityContext (runs after JwtAuthenticationFilter)
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            MDC.put("username", LogMasker.maskMdcValue(auth.getName()));
            if (auth.getPrincipal() instanceof UserPrincipal) {
                UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
                if (principal.getId() != null) {
                    MDC.put("userId", LogMasker.maskMdcValue(principal.getId().toString()));
                }
            }
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            // Clean up to prevent context leak
            MDC.remove("traceId");
            MDC.remove("spanId");
            MDC.remove("correlationId");
            MDC.remove("requestId");
            MDC.remove("userId");
            MDC.remove("username");
            MDC.remove("uri");
            MDC.remove("method");
        }
    }
}

