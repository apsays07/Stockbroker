package com.riseup.monitoring.metrics;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HighCardinalityFilterTests {

    private final HighCardinalityFilter filter = new HighCardinalityFilter();

    @Test
    void testSanitizeTagValueUUID() {
        String input = "68d4481b-6208-4af0-908d-6c2d1f5fec7c";
        String output = filter.sanitizeTagValue(input);
        assertEquals("{id}", output);
    }

    @Test
    void testSanitizeTagValueNormal() {
        String input = "order-service";
        String output = filter.sanitizeTagValue(input);
        assertEquals("order-service", output);
    }
}
