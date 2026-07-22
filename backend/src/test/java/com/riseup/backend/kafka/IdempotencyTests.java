package com.riseup.backend.kafka;

import com.riseup.backend.kafka.repository.ProcessedEventRepository;
import com.riseup.backend.kafka.service.IdempotentConsumerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class IdempotencyTests {

    @Mock
    private ProcessedEventRepository processedEventRepository;

    @InjectMocks
    private IdempotentConsumerService idempotencyService;

    @Test
    public void testCheckAndMarkProcessedFirstTime() {
        String eventId = "uniq-event-111";
        when(processedEventRepository.existsById(eventId)).thenReturn(false);

        boolean isDuplicate = idempotencyService.checkAndMarkProcessed(eventId);

        assertFalse(isDuplicate);
        verify(processedEventRepository, times(1)).saveAndFlush(any());
    }

    @Test
    public void testCheckAndMarkProcessedSecondTime() {
        String eventId = "duplicate-event-222";
        when(processedEventRepository.existsById(eventId)).thenReturn(true);

        boolean isDuplicate = idempotencyService.checkAndMarkProcessed(eventId);

        assertTrue(isDuplicate);
        verify(processedEventRepository, never()).saveAndFlush(any());
    }
}
