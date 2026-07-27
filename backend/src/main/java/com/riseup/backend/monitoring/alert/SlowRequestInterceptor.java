package com.riseup.backend.monitoring.alert;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class SlowRequestInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(SlowRequestInterceptor.class);
    private static final long THRESHOLD_MS = 500;
    
    private final List<Map<String, Object>> slowRequests = new CopyOnWriteArrayList<>();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute("startTime", System.currentTimeMillis());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        Long startTime = (Long) request.getAttribute("startTime");
        if (startTime == null) {
            return;
        }

        long duration = System.currentTimeMillis() - startTime;
        if (duration > THRESHOLD_MS) {
            String uri = request.getRequestURI();
            String method = request.getMethod();
            int status = response.getStatus();

            String user = "anonymous";
            if (SecurityContextHolder.getContext().getAuthentication() != null) {
                user = SecurityContextHolder.getContext().getAuthentication().getName();
            }

            String correlationId = MDC.get("correlationId");
            String traceId = MDC.get("traceId");

            Map<String, Object> record = new LinkedHashMap<>();
            record.put("timestamp", Instant.now().toString());
            record.put("uri", uri);
            record.put("method", method);
            record.put("status", status);
            record.put("user", user);
            record.put("executionTimeMs", duration);
            record.put("correlationId", correlationId != null ? correlationId : "none");
            record.put("traceId", traceId != null ? traceId : "none");

            log.warn("SLOW REQUEST DETECTED: Method: {}, URI: {}, Time: {}ms, User: {}, CorrelationId: {}, TraceId: {}",
                    method, uri, duration, user, correlationId, traceId);

            synchronized (slowRequests) {
                if (slowRequests.size() >= 100) {
                    slowRequests.remove(0);
                }
                slowRequests.add(record);
            }
        }
    }

    public List<Map<String, Object>> getSlowRequests() {
        return new ArrayList<>(slowRequests);
    }
}
