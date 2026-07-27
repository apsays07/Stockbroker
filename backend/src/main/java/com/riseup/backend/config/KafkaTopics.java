package com.riseup.backend.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
public class KafkaTopics {

    public static final String USER_EVENTS = "user-events";
    public static final String ORDER_EVENTS = "orders.events";
    public static final String WALLET_EVENTS = "wallet.events";
    public static final String PORTFOLIO_EVENTS = "portfolio.events";
    public static final String WATCHLIST_EVENTS = "watchlist-events";
    public static final String NOTIFICATION_EVENTS = "notification.events";
    public static final String AUDIT_EVENTS = "audit-events";
    public static final String MARKET_EVENTS = "market-events";
    public static final String DEAD_LETTER_EVENTS = "outbox.dlq";
    public static final String TRADE_EVENTS = "trade.events";

    @Bean
    public NewTopic userEvents() {
        return TopicBuilder.name(USER_EVENTS)
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "604800000") // 7 days
                .config("cleanup.policy", "delete")
                .build();
    }

    @Bean
    public NewTopic orderEvents() {
        return TopicBuilder.name(ORDER_EVENTS)
                .partitions(6)
                .replicas(1)
                .config("retention.ms", "604800000") // 7 days
                .config("cleanup.policy", "delete")
                .build();
    }

    @Bean
    public NewTopic walletEvents() {
        return TopicBuilder.name(WALLET_EVENTS)
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "604800000") // 7 days
                .config("cleanup.policy", "delete")
                .build();
    }

    @Bean
    public NewTopic portfolioEvents() {
        return TopicBuilder.name(PORTFOLIO_EVENTS)
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "604800000") // 7 days
                .config("cleanup.policy", "delete")
                .build();
    }

    @Bean
    public NewTopic watchlistEvents() {
        return TopicBuilder.name(WATCHLIST_EVENTS)
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "604800000") // 7 days
                .config("cleanup.policy", "delete")
                .build();
    }

    @Bean
    public NewTopic notificationEvents() {
        return TopicBuilder.name(NOTIFICATION_EVENTS)
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "259200000") // 3 days
                .config("cleanup.policy", "delete")
                .build();
    }

    @Bean
    public NewTopic auditEvents() {
        return TopicBuilder.name(AUDIT_EVENTS)
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "2592000000") // 30 days
                .config("cleanup.policy", "delete")
                .build();
    }

    @Bean
    public NewTopic marketEvents() {
        return TopicBuilder.name(MARKET_EVENTS)
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "86400000") // 1 day
                .config("cleanup.policy", "delete")
                .build();
    }

    @Bean
    public NewTopic deadLetterEvents() {
        return TopicBuilder.name(DEAD_LETTER_EVENTS)
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "2592000000") // 30 days
                .config("cleanup.policy", "delete")
                .build();
    }

    @Bean
    public NewTopic tradeEvents() {
        return TopicBuilder.name(TRADE_EVENTS)
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "604800000") // 7 days
                .config("cleanup.policy", "delete")
                .build();
    }

    @Bean
    public NewTopic walletCompensationDlq() {
        return TopicBuilder.name("wallet.compensation.dlq")
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "2592000000") // 30 days
                .config("cleanup.policy", "delete")
                .build();
    }

    @Bean
    public NewTopic tradeCompensationDlq() {
        return TopicBuilder.name("trade.compensation.dlq")
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "2592000000") // 30 days
                .config("cleanup.policy", "delete")
                .build();
    }

    @Bean
    public NewTopic portfolioCompensationDlq() {
        return TopicBuilder.name("portfolio.compensation.dlq")
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "2592000000") // 30 days
                .config("cleanup.policy", "delete")
                .build();
    }
}
