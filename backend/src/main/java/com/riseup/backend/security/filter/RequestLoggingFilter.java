package com.riseup.backend.security.filter;

import com.riseup.backend.core.util.LogMasker;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.ThreadLocalRandom;

@Component
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE + 20) // Runs after CorrelationIdFilter and tracing configurations
public class RequestLoggingFilter extends OncePerRequestFilter {

    @Value("${logging.sampling.success-rate:0.1}")
    private double successRate;

    @Value("${logging.sampling.slow-threshold:500}")
    private long slowThresholdMs;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        long startTime = System.currentTimeMillis();
        
        try {
            filterChain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            
            String method = request.getMethod();
            String uri = request.getRequestURI();
            int status = response.getStatus();
            
            // Censor query string using the centralized LogMasker
            String queryString = request.getQueryString();
            String sanitizedQuery = "";
            if (queryString != null) {
                sanitizedQuery = "?" + LogMasker.mask(queryString);
            }
            
            // Determine if we should log based on sampling rules
            boolean isError = status >= 400;
            boolean isSlow = duration >= slowThresholdMs;
            boolean shouldLog = isError || isSlow || (ThreadLocalRandom.current().nextDouble() < successRate);

            if (shouldLog && !uri.contains("/actuator/prometheus")) {
                String size = response.getHeader("Content-Length");
                if (size == null || size.isBlank()) {
                    size = "unknown";
                }

                String mdcCorrelationId = org.slf4j.MDC.get("correlationId");
                String mdcTraceId = org.slf4j.MDC.get("traceId");

                // Note: Request body is intentionally excluded from logs for security.
                if (isSlow) {
                    Marker perfMarker = MarkerFactory.getMarker("PERFORMANCE");
                    log.info(perfMarker, "HTTP Request: Path={}{}, Status={}, Latency={}ms, Size={}, CorrelationId={}, TraceId={}", 
                            LogMasker.mask(uri), sanitizedQuery, status, duration, size, mdcCorrelationId, mdcTraceId);
                } else {
                    log.info("HTTP Request: Path={}{}, Status={}, Latency={}ms, Size={}, CorrelationId={}, TraceId={}", 
                            LogMasker.mask(uri), sanitizedQuery, status, duration, size, mdcCorrelationId, mdcTraceId);
                }
            }
        }
    }
}

