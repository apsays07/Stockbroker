package com.riseup.gateway.filter;

import com.riseup.backend.core.constants.ApiConstants;
import com.riseup.backend.core.util.LogMasker;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import io.micrometer.tracing.Tracer;
import lombok.RequiredArgsConstructor;

import java.net.InetSocketAddress;
import java.net.URI;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Component
@Slf4j
@RequiredArgsConstructor
public class RequestLoggingGlobalFilter implements GlobalFilter, Ordered {

    private final Tracer tracer;

    @Value("${logging.sampling.success-rate:0.1}")
    private double successRate;

    @Value("${logging.sampling.slow-threshold:500}")
    private long slowThresholdMs;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long startTime = System.currentTimeMillis();
        ServerHttpRequest request = exchange.getRequest();
        
        String correlationId = request.getHeaders().getFirst(ApiConstants.CORRELATION_ID_HEADER);
        if (correlationId == null) {
            correlationId = UUID.randomUUID().toString();
        }

        String finalCorrelationId = correlationId;

        return ReactiveSecurityContextHolder.getContext()
                .map(ctx -> ctx.getAuthentication().getName())
                .defaultIfEmpty("anonymous")
                .flatMap(username -> 
                    chain.filter(exchange).doFinally(signalType -> {
                        long duration = System.currentTimeMillis() - startTime;
                        ServerHttpResponse response = exchange.getResponse();
                        
                        String responseSize = String.valueOf(response.getHeaders().getContentLength());
                        if (responseSize.equals("-1")) responseSize = "chunked";
                        
                        int statusCodeVal = (response.getStatusCode() != null) ? response.getStatusCode().value() : 200;
                        
                        // Determine if we should log based on sampling rules
                        boolean isError = statusCodeVal >= 400;
                        boolean isSlow = duration >= slowThresholdMs;
                        boolean shouldLog = isError || isSlow || (ThreadLocalRandom.current().nextDouble() < successRate);

                        if (shouldLog) {
                            String activeTraceId = null;
                            if (tracer != null && tracer.currentSpan() != null) {
                                activeTraceId = tracer.currentSpan().context().traceId();
                            }
                            if (activeTraceId == null) activeTraceId = finalCorrelationId;
                            
                            // Apply masking to URL and query params
                            String sanitizedPath = LogMasker.mask(request.getURI().getPath());
                            String query = request.getURI().getQuery();
                            String sanitizedQuery = (query != null) ? "?" + LogMasker.mask(query) : "";

                            // Note: Request body is intentionally excluded from logs for security.
                            if (isSlow) {
                                Marker perfMarker = MarkerFactory.getMarker("PERFORMANCE");
                                log.info(perfMarker, "Gateway Request: Path={}{}, Status={}, Latency={}ms, Size={}, CorrelationId={}, TraceId={}",
                                        sanitizedPath, sanitizedQuery, statusCodeVal, duration, responseSize, finalCorrelationId, activeTraceId);
                            } else {
                                log.info("Gateway Request: Path={}{}, Status={}, Latency={}ms, Size={}, CorrelationId={}, TraceId={}",
                                        sanitizedPath, sanitizedQuery, statusCodeVal, duration, responseSize, finalCorrelationId, activeTraceId);
                            }
                        }
                    })
                );
    }

    @Override
    public int getOrder() {
        return -99;
    }
}

