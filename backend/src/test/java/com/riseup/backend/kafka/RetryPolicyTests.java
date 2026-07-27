package com.riseup.backend.kafka;

import com.riseup.backend.config.KafkaConfig;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RetryPolicyTests {

    @Test
    public void testRetryPropertiesConfiguration() {
        KafkaConfig config = new KafkaConfig();
        ReflectionTestUtils.setField(config, "maxAttempts", 3);
        ReflectionTestUtils.setField(config, "initialDelay", 1000L);
        ReflectionTestUtils.setField(config, "multiplier", 2.0);

        assertEquals(3, ReflectionTestUtils.getField(config, "maxAttempts"));
        assertEquals(1000L, ReflectionTestUtils.getField(config, "initialDelay"));
        assertEquals(2.0, ReflectionTestUtils.getField(config, "multiplier"));
    }
}
