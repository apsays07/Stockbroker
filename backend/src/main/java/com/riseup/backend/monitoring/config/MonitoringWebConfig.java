package com.riseup.backend.monitoring.config;

import com.riseup.backend.monitoring.alert.SlowRequestInterceptor;
import io.micrometer.observation.ObservationRegistry;
import io.micrometer.observation.aop.ObservedAspect;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class MonitoringWebConfig implements WebMvcConfigurer {

    private final SlowRequestInterceptor slowRequestInterceptor;

    public MonitoringWebConfig(SlowRequestInterceptor slowRequestInterceptor) {
        this.slowRequestInterceptor = slowRequestInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(slowRequestInterceptor);
    }

    @Bean
    public ObservedAspect observedAspect(ObservationRegistry observationRegistry) {
        return new ObservedAspect(observationRegistry);
    }
}
