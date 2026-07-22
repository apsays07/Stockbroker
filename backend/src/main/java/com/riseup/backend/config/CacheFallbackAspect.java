package com.riseup.backend.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Aspect
@Component
public class CacheFallbackAspect {

    private final Timer fallbackTimer;

    public CacheFallbackAspect(MeterRegistry meterRegistry) {
        this.fallbackTimer = meterRegistry.timer("cache_fallback_latency");
    }

    @Around("@annotation(org.springframework.cache.annotation.Cacheable)")
    public Object measureFallback(ProceedingJoinPoint joinPoint) throws Throwable {
        CacheFallbackContext.clear();
        long start = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            if (CacheFallbackContext.isFallback()) {
                long durationNs = System.nanoTime() - start;
                fallbackTimer.record(durationNs, TimeUnit.NANOSECONDS);
            }
            CacheFallbackContext.clear();
        }
    }
}
