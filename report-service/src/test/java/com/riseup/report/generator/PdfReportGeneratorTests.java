package com.riseup.report.generator;

import com.riseup.report.entity.enums.ReportFormat;
import com.riseup.report.entity.enums.ReportType;
import com.riseup.report.generator.pdf.PdfReportGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class PdfReportGeneratorTests {

    private PdfReportGenerator generator;

    @BeforeEach
    void setUp() {
        generator = new PdfReportGenerator();
    }

    @Test
    void testFormatIsPdf() {
        assertEquals(ReportFormat.PDF, generator.getFormat());
    }

    @Test
    void testGeneratePdfDocumentSuccess() {
        UUID userId = UUID.randomUUID();
        Instant now = Instant.now();
        List<Map<String, Object>> dataset = List.of(
                Map.of("symbol", "AAPL", "price", 185.50, "qty", 10),
                Map.of("symbol", "GOOGL", "price", 140.25, "qty", 25)
        );

        byte[] pdfBytes = generator.generate(ReportType.PORTFOLIO_SUMMARY, userId, now, dataset, "TEST WATERMARK");
        assertNotNull(pdfBytes);
        assertTrue(pdfBytes.length > 0);
        // PDF header magic bytes %PDF-
        String magic = new String(Arrays.copyOfRange(pdfBytes, 0, 5));
        assertEquals("%PDF-", magic);
    }
}
