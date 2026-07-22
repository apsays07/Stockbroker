package com.riseup.backend.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerGroupsConfig {

    @Bean
    public GroupedOpenApi authApi() {
        return GroupedOpenApi.builder()
                .group("Authentication APIs")
                .pathsToMatch("/api/auth/**")
                .build();
    }

    @Bean
    public GroupedOpenApi marketApi() {
        return GroupedOpenApi.builder()
                .group("Market APIs")
                .pathsToMatch("/api/stocks/**", "/api/ipos/**", "/api/ipo/**", "/api/v1/ipo/**", "/api/indices")
                .build();
    }

    @Bean
    public GroupedOpenApi watchlistApi() {
        return GroupedOpenApi.builder()
                .group("Watchlist APIs")
                .pathsToMatch("/api/watchlist/**")
                .build();
    }

    @Bean
    public GroupedOpenApi walletApi() {
        return GroupedOpenApi.builder()
                .group("Wallet APIs")
                .pathsToMatch("/api/wallet/**")
                .build();
    }

    @Bean
    public GroupedOpenApi portfolioApi() {
        return GroupedOpenApi.builder()
                .group("Portfolio APIs")
                .pathsToMatch("/api/portfolio/**", "/api/v1/reports/**")
                .build();
    }

    @Bean
    public GroupedOpenApi tradingApi() {
        return GroupedOpenApi.builder()
                .group("Trading APIs")
                .pathsToMatch("/api/orders/**", "/api/trades/**")
                .build();
    }

    @Bean
    public GroupedOpenApi notificationApi() {
        return GroupedOpenApi.builder()
                .group("Notification APIs")
                .pathsToMatch("/api/notifications/**", "/api/alerts/**")
                .build();
    }

    @Bean
    public GroupedOpenApi dashboardApi() {
        return GroupedOpenApi.builder()
                .group("Dashboard APIs")
                .pathsToMatch("/api/dashboard/**")
                .build();
    }

    @Bean
    public GroupedOpenApi adminApi() {
        return GroupedOpenApi.builder()
                .group("Admin APIs")
                .pathsToMatch("/api/admin/**")
                .build();
    }
}
