package com.riseup.backend.audit;

import com.riseup.backend.audit.controller.AdminAuditController;
import com.riseup.backend.audit.dto.AuditLogResponse;
import com.riseup.backend.audit.dto.AuditStatisticsResponse;
import com.riseup.backend.audit.service.AuditService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class AdminAuditControllerTests {

    private MockMvc mockMvc;
    private AuditService auditService;

    @BeforeEach
    public void setup() {
        auditService = Mockito.mock(AuditService.class);
        AdminAuditController controller = new AdminAuditController(auditService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
    }

    @Test
    public void testSearchLogs() throws Exception {
        AuditLogResponse res = new AuditLogResponse(
                1L,
                null,
                "admin@riseup.com",
                "LOGIN",
                "details",
                "description",
                "127.0.0.1",
                "Chrome",
                "Windows",
                "Desktop",
                "requestId",
                "/endpoint",
                "POST",
                12L,
                "FAST",
                "USER",
                "id",
                null,
                null,
                "SUCCESS",
                null,
                200,
                "Authentication",
                Instant.now()
        );

        Mockito.when(auditService.search(any(), any())).thenReturn(
                new PageImpl<>(List.of(res), org.springframework.data.domain.PageRequest.of(0, 20), 1)
        );

        mockMvc.perform(get("/api/admin/audit")
                        .param("email", "admin@riseup.com")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].userEmail").value("admin@riseup.com"))
                .andExpect(jsonPath("$.data.content[0].actionType").value("LOGIN"));
    }

    @Test
    public void testGetStatistics() throws Exception {
        AuditStatisticsResponse stats = new AuditStatisticsResponse(10, 8, 2, 5, 1, 3, 2, new ArrayList<>());
        Mockito.when(auditService.getStatistics()).thenReturn(stats);

        mockMvc.perform(get("/api/admin/audit/statistics")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalEvents").value(10))
                .andExpect(jsonPath("$.data.successfulEvents").value(8));
    }

    @Test
    public void testExportCsv() throws Exception {
        Mockito.when(auditService.exportCsv(any())).thenReturn("csv-data".getBytes());

        mockMvc.perform(get("/api/admin/audit/export/csv"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"audit_logs.csv\""));
    }

    @Test
    public void testExportPdf() throws Exception {
        Mockito.when(auditService.exportPdf(any())).thenReturn("pdf-data".getBytes());

        mockMvc.perform(get("/api/admin/audit/export/pdf"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"audit_logs.pdf\""));
    }
}
