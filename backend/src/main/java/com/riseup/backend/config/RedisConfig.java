package com.riseup.backend.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.support.NoOpCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableCaching
@Slf4j
public class RedisConfig implements CachingConfigurer {

    @org.springframework.beans.factory.annotation.Autowired
    private io.micrometer.core.instrument.MeterRegistry meterRegistry;

    @Value("${spring.data.redis.host:localhost}")
    private String redisHost;

    @Value("${spring.data.redis.port:6379}")
    private int redisPort;

    // --- Redis Connection Factories for Database Separation ---

    @Bean
    @Primary
    public RedisConnectionFactory cacheConnectionFactory() {
        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration(redisHost, redisPort);
        config.setDatabase(0); // DB 0 -> Spring Cache
        return new LettuceConnectionFactory(config);
    }

    @Bean
    public RedisConnectionFactory rateLimitConnectionFactory() {
        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration(redisHost, redisPort);
        config.setDatabase(1); // DB 1 -> Rate Limiting
        return new LettuceConnectionFactory(config);
    }

    @Bean
    public RedisConnectionFactory lockConnectionFactory() {
        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration(redisHost, redisPort);
        config.setDatabase(2); // DB 2 -> Distributed Locks
        return new LettuceConnectionFactory(config);
    }

    // --- Redis Templates corresponding to Databases ---

    @Bean
    @Primary
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory cacheConnectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(cacheConnectionFactory);
        configureSerializer(template);
        return template;
    }

    @Bean
    public RedisTemplate<String, Object> rateLimitRedisTemplate() {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(rateLimitConnectionFactory());
        configureSerializer(template);
        return template;
    }

    @Bean
    public RedisTemplate<String, Object> lockRedisTemplate() {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(lockConnectionFactory());
        configureSerializer(template);
        return template;
    }

    private void configureSerializer(RedisTemplate<String, Object> template) {
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer();

        template.setKeySerializer(stringSerializer);
        template.setValueSerializer(jsonSerializer);
        template.setHashKeySerializer(stringSerializer);
        template.setHashValueSerializer(jsonSerializer);
    }

    // --- Cache Manager configurations (Conditional) ---

    @Bean
    @Primary
    @ConditionalOnProperty(name = "app.cache.enabled", havingValue = "true", matchIfMissing = true)
    public CacheManager cacheManager(
            RedisConnectionFactory cacheConnectionFactory,
            @Value("${redis.cache.market-data.ttl:5}") long marketDataTtl,
            @Value("${redis.cache.market-overview.ttl:15}") long marketOverviewTtl,
            @Value("${redis.cache.portfolio.ttl:30}") long portfolioTtl,
            @Value("${redis.cache.dashboard.ttl:30}") long dashboardTtl,
            @Value("${redis.cache.watchlist.ttl:300}") long watchlistTtl,
            @Value("${redis.cache.notification.ttl:30}") long notificationTtl) {

        log.info("Redis Caching initialized. Operating on DB 0.");

        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofSeconds(15))
                .disableCachingNullValues()
                .computePrefixWith(cacheName -> "cache:" + cacheName + "::")
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer()));

        Map<String, RedisCacheConfiguration> initialConfigs = new HashMap<>();
        initialConfigs.put("market-data", defaultConfig.entryTtl(Duration.ofSeconds(marketDataTtl)));
        initialConfigs.put("market-overview", defaultConfig.entryTtl(Duration.ofSeconds(marketOverviewTtl)));
        initialConfigs.put("stock-details", defaultConfig.entryTtl(Duration.ofSeconds(marketDataTtl)));
        initialConfigs.put("stock-search", defaultConfig.entryTtl(Duration.ofSeconds(marketDataTtl)));

        initialConfigs.put("portfolio-summary", defaultConfig.entryTtl(Duration.ofSeconds(portfolioTtl)));
        initialConfigs.put("portfolio-holdings", defaultConfig.entryTtl(Duration.ofSeconds(portfolioTtl)));

        initialConfigs.put("watchlist", defaultConfig.entryTtl(Duration.ofSeconds(watchlistTtl)));
        initialConfigs.put("watchlist-summary", defaultConfig.entryTtl(Duration.ofSeconds(watchlistTtl)));
        initialConfigs.put("wallet", defaultConfig.entryTtl(Duration.ofSeconds(portfolioTtl)));

        initialConfigs.put("dashboard", defaultConfig.entryTtl(Duration.ofSeconds(dashboardTtl)));
        initialConfigs.put("admin-dashboard", defaultConfig.entryTtl(Duration.ofSeconds(dashboardTtl)));
        initialConfigs.put("notifications", defaultConfig.entryTtl(Duration.ofSeconds(notificationTtl)));

        return RedisCacheManager.builder(cacheConnectionFactory)
                .transactionAware()
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(initialConfigs)
                .build();
    }

    @Bean
    @ConditionalOnProperty(name = "app.cache.enabled", havingValue = "false")
    public CacheManager noOpCacheManager() {
        log.info("NoOp Caching Manager initialized. Caching is disabled.");
        return new NoOpCacheManager();
    }

    // --- Custom Cache Error Handler to enable Graceful Fallback ---

    @Override
    public CacheErrorHandler errorHandler() {
        return new CustomCacheErrorHandler(meterRegistry);
    }
}
