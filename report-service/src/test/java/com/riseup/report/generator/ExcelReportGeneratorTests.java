package com.riseup.report.generator;

import com.riseup.report.entity.enums.ReportFormat;
import com.riseup.report.entity.enums.ReportType;
import com.riseup.report.generator.excel.ExcelReportGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ExcelReportGeneratorTests {

    private ExcelReportGenerator generator;

    @BeforeEach
    void setUp() {
        generator = new ExcelReportGenerator();
    }

    @Test
    void testFormatIsExcel() {
        assertEquals(ReportFormat.EXCEL, generator.getFormat());
    }

    @Test
    void testGenerateExcelWorkbookSuccess() {
        UUID userId = UUID.randomUUID();
        Instant now = Instant.now();
        List<Map<String, Object>> dataset = List.of(
                Map.of("tradeId", "T-01", "amount", 5000.00),
                Map.of("tradeId", "T-02", "amount", 12000.50)
        );

        byte[] excelBytes = generator.generate(ReportType.TRADE_HISTORY, userId, now, dataset, "CONFIDENTIAL");
        assertNotNull(excelBytes);
        assertTrue(excelBytes.length > 0);
    }
}
