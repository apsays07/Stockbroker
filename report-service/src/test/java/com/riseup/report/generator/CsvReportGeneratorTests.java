package com.riseup.report.generator;

import com.riseup.report.entity.enums.ReportFormat;
import com.riseup.report.entity.enums.ReportType;
import com.riseup.report.generator.csv.CsvReportGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class CsvReportGeneratorTests {

    private CsvReportGenerator generator;

    @BeforeEach
    void setUp() {
        generator = new CsvReportGenerator();
    }

    @Test
    void testFormatIsCsv() {
        assertEquals(ReportFormat.CSV, generator.getFormat());
    }

    @Test
    void testGenerateCsvExportSuccess() {
        UUID userId = UUID.randomUUID();
        Instant now = Instant.now();
        List<Map<String, Object>> dataset = List.of(
                Map.of("symbol", "MSFT", "price", 400.00),
                Map.of("symbol", "AMZN", "price", 175.00)
        );

        byte[] csvBytes = generator.generate(ReportType.HOLDINGS, userId, now, dataset, null);
        assertNotNull(csvBytes);
        String csvText = new String(csvBytes, StandardCharsets.UTF_8);
        assertTrue(csvText.contains("symbol"));
        assertTrue(csvText.contains("MSFT"));
    }
}
