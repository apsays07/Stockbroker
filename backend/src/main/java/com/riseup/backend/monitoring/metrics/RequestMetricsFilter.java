package com.riseup.backend.monitoring.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class RequestMetricsFilter implements Filter {

    private final MeterRegistry meterRegistry;
    private final Counter totalRequestsCounter;
    private final Counter response4xxCounter;
    private final Counter response5xxCounter;

    private final Map<String, AtomicLong> requestCounts = new ConcurrentHashMap<>();
    private final Map<String, AtomicLong> response4xxCounts = new ConcurrentHashMap<>();
    private final Map<String, AtomicLong> response5xxCounts = new ConcurrentHashMap<>();
    private final Map<String, AtomicLong> totalLatency = new ConcurrentHashMap<>();

    public RequestMetricsFilter(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        this.totalRequestsCounter = meterRegistry.counter("riseup.http.requests.total");
        this.response4xxCounter = meterRegistry.counter("riseup.http.responses.4xx.total");
        this.response5xxCounter = meterRegistry.counter("riseup.http.responses.5xx.total");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (!(request instanceof HttpServletRequest) || !(response instanceof HttpServletResponse)) {
            chain.doFilter(request, response);
            return;
        }

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String uri = httpRequest.getRequestURI();
        String method = httpRequest.getMethod();
        long startTime = System.currentTimeMillis();

        try {
            chain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            int status = httpResponse.getStatus();

            totalRequestsCounter.increment();
            requestCounts.computeIfAbsent(uri, k -> new AtomicLong(0)).incrementAndGet();
            totalLatency.computeIfAbsent(uri, k -> new AtomicLong(0)).addAndGet(duration);

            if (status >= 400 && status < 500) {
                response4xxCounter.increment();
                response4xxCounts.computeIfAbsent(uri, k -> new AtomicLong(0)).incrementAndGet();
            } else if (status >= 500) {
                response5xxCounter.increment();
                response5xxCounts.computeIfAbsent(uri, k -> new AtomicLong(0)).incrementAndGet();
            }

            meterRegistry.timer("riseup.http.request.duration", "uri", uri, "method", method, "status", String.valueOf(status))
                    .record(duration, java.util.concurrent.TimeUnit.MILLISECONDS);
        }
    }

    public List<Map<String, Object>> getTop4xxEndpoints() {
        return getTopEndpoints(response4xxCounts);
    }

    public List<Map<String, Object>> getTop5xxEndpoints() {
        return getTopEndpoints(response5xxCounts);
    }

    public List<Map<String, Object>> getAverageLatencies() {
        List<Map<String, Object>> list = new ArrayList<>();
        totalLatency.forEach((uri, latencyAccum) -> {
            long count = requestCounts.getOrDefault(uri, new AtomicLong(1)).get();
            double avg = (double) latencyAccum.get() / (count > 0 ? count : 1);
            Map<String, Object> item = new HashMap<>();
            item.put("uri", uri);
            item.put("averageLatencyMs", avg);
            item.put("requestCount", count);
            list.add(item);
        });
        list.sort((a, b) -> Double.compare((double) b.get("averageLatencyMs"), (double) a.get("averageLatencyMs")));
        return list.subList(0, Math.min(10, list.size()));
    }

    private List<Map<String, Object>> getTopEndpoints(Map<String, AtomicLong> countsMap) {
        List<Map<String, Object>> list = new ArrayList<>();
        countsMap.forEach((uri, count) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("uri", uri);
            item.put("count", count.get());
            list.add(item);
        });
        list.sort((a, b) -> Long.compare((long) b.get("count"), (long) a.get("count")));
        return list.subList(0, Math.min(10, list.size()));
    }
}
