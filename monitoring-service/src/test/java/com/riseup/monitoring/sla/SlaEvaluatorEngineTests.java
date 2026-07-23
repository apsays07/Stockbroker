package com.riseup.monitoring.sla;

import com.riseup.monitoring.entity.SlaRecord;
import com.riseup.monitoring.repository.SlaRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class SlaEvaluatorEngineTests {

    @Mock
    private AvailabilityCalculator availabilityCalculator;

    @Mock
    private LatencyCalculator latencyCalculator;

    @Mock
    private SlaRecordRepository slaRecordRepository;

    @InjectMocks
    private SlaEvaluatorEngine slaEvaluatorEngine;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testEvaluateSlaMet() {
        when(availabilityCalculator.calculateAvailability(10000L, 2L)).thenReturn(new BigDecimal("99.980"));
        when(slaRecordRepository.save(any(SlaRecord.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SlaRecord record = slaEvaluatorEngine.evaluateSla("order-service", 10000L, 2L, 45.0, 120.0);

        assertNotNull(record);
        assertEquals("order-service", record.getServiceName());
        assertTrue(record.getSlaMet());
        assertEquals(new BigDecimal("99.980"), record.getAvailabilityPct());
    }
}
