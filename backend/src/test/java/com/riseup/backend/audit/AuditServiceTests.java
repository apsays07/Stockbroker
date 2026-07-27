package com.riseup.backend.audit;

import com.riseup.backend.audit.domain.AuditActionType;
import com.riseup.backend.audit.domain.AuditLog;
import com.riseup.backend.audit.domain.AuditModule;
import com.riseup.backend.audit.domain.AuditStatus;
import com.riseup.backend.audit.dto.AuditFilterRequest;
import com.riseup.backend.audit.dto.AuditStatisticsResponse;
import com.riseup.backend.audit.repository.AuditLogRepository;
import com.riseup.backend.audit.service.AuditServiceImpl;
import com.riseup.backend.auth.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;

public class AuditServiceTests {

    @Test
    public void testSearchAndStatisticsAndExport() {
        AuditLogRepository auditLogRepository = Mockito.mock(AuditLogRepository.class);
        UserRepository userRepository = Mockito.mock(UserRepository.class);

        AuditServiceImpl service = new AuditServiceImpl(auditLogRepository, userRepository, Mockito.mock(com.riseup.backend.kafka.service.KafkaEventPublisher.class), 365);

        AuditLog log = AuditLog.builder()
                .id(1L)
                .actionType(AuditActionType.LOGIN)
                .status(AuditStatus.SUCCESS)
                .module(AuditModule.AUTH)
                .build();
        log.setCreatedAt(Instant.now());

        Page<AuditLog> logPage = new PageImpl<>(List.of(log));
        Mockito.when(auditLogRepository.findAll(any(Specification.class), any(PageRequest.class))).thenReturn(logPage);
        Mockito.when(auditLogRepository.findAll(any(Specification.class))).thenReturn(List.of(log));

        Mockito.when(auditLogRepository.count()).thenReturn(10L);
        Mockito.when(auditLogRepository.countByStatus(AuditStatus.SUCCESS)).thenReturn(8L);
        Mockito.when(auditLogRepository.countByStatus(AuditStatus.FAILED)).thenReturn(2L);
        Mockito.when(auditLogRepository.findMostActiveUsers(any())).thenReturn(new ArrayList<>());

        AuditFilterRequest filter = new AuditFilterRequest("user@test.com", "LOGIN", null, "SUCCESS", null, null, null, null);
        var result = service.search(filter, PageRequest.of(0, 10));
        assertNotNull(result);
        assertEquals(1, result.getContent().size());

        AuditStatisticsResponse stats = service.getStatistics();
        assertEquals(10, stats.totalEvents());
        assertEquals(8, stats.successfulEvents());
        assertEquals(2, stats.failedEvents());

        byte[] csv = service.exportCsv(filter);
        assertNotNull(csv);
        String csvStr = new String(csv);
        assertTrue(csvStr.contains("Timestamp,User,Action,Module,Entity,Status,IP,Browser"));
        assertTrue(csvStr.contains("LOGIN"));

        byte[] pdf = service.exportPdf(filter);
        assertNotNull(pdf);
        assertTrue(pdf.length > 0);
    }
}
