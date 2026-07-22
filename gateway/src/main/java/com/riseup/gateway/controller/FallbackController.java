package com.riseup.gateway.controller;

import io.micrometer.tracing.Tracer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class FallbackController {

    private final Tracer tracer;

    public FallbackController(Tracer tracer) {
        this.tracer = tracer;
    }

    @RequestMapping({"/fallback", "/fallback/backend"})
    public ResponseEntity<Map<String, Object>> fallback(ServerWebExchange exchange) {
        // Resolve original request path
        java.util.Set<java.net.URI> originalUris = exchange.getAttribute(org.springframework.cloud.gateway.support.ServerWebExchangeUtils.GATEWAY_ORIGINAL_REQUEST_URL_ATTR);
        String path = "/unknown";
        if (originalUris != null && !originalUris.isEmpty()) {
            path = originalUris.iterator().next().getPath();
        } else {
            path = exchange.getRequest().getURI().getPath();
        }

        // Get traceId from the active micrometer tracing context
        String traceId = "";
        if (tracer != null && tracer.currentSpan() != null && tracer.currentSpan().context() != null) {
            traceId = tracer.currentSpan().context().traceId();
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", 503);
        body.put("error", "Service Unavailable");
        body.put("path", path);
        body.put("traceId", traceId);

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }
}
