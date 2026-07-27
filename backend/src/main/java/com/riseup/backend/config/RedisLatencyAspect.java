package com.riseup.backend.config;

import com.riseup.backend.monitoring.service.PerformanceMetricsService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class RedisLatencyAspect {

    private final PerformanceMetricsService performanceMetricsService;

    public RedisLatencyAspect(PerformanceMetricsService performanceMetricsService) {
        this.performanceMetricsService = performanceMetricsService;
    }

    @Around("execution(* org.springframework.cache.Cache.get(..)) " +
            "|| execution(* org.springframework.cache.Cache.put(..)) " +
            "|| execution(* org.springframework.cache.Cache.evict(..)) " +
            "|| execution(* org.springframework.cache.Cache.clear(..))")
    public Object measureRedisLatency(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            return joinPoint.proceed();
        } finally {
            long duration = System.currentTimeMillis() - start;
            performanceMetricsService.recordRedisQueryTime(duration);
        }
    }
}
