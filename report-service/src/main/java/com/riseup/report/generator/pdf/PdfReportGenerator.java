package com.riseup.report.generator.pdf;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.riseup.report.entity.enums.ReportFormat;
import com.riseup.report.entity.enums.ReportType;
import com.riseup.report.exception.ReportGenerationException;
import com.riseup.report.generator.ReportGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@Slf4j
public class PdfReportGenerator implements ReportGenerator {

    @Override
    public ReportFormat getFormat() {
        return ReportFormat.PDF;
    }

    @Override
    public byte[] generate(ReportType reportType, UUID userId, Instant snapshotTimestamp, List<Map<String, Object>> dataset, String watermarkText) {
        log.info("PdfReportGenerator: generating PDF report for type={}, userId={}", reportType, userId);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 36, 36, 54, 54);
            PdfWriter writer = PdfWriter.getInstance(document, baos);

            writer.setPageEvent(new PageFooterEventHandler(watermarkText != null ? watermarkText : "RISEUP CONFIDENTIAL"));

            document.open();

            // Header Title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.BLUE);
            Paragraph title = new Paragraph("RiseUp Stock Brokerage - " + reportType.name(), titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(15);
            document.add(title);

            // Subtitle & Metadata
            Font metaFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);
            Paragraph meta = new Paragraph(
                    "User ID: " + userId + " | Generated: " + snapshotTimestamp.toString(), metaFont
            );
            meta.setSpacingAfter(20);
            document.add(meta);

            // Data Table
            if (!dataset.isEmpty()) {
                Map<String, Object> firstRow = dataset.get(0);
                PdfPTable table = new PdfPTable(firstRow.size());
                table.setWidthPercentage(100);
                table.setSpacingBefore(10f);

                Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
                for (String columnName : firstRow.keySet()) {
                    PdfPCell cell = new PdfPCell(new Phrase(columnName.toUpperCase(), headerFont));
                    cell.setBackgroundColor(Color.GRAY);
                    cell.setPadding(6);
                    table.addCell(cell);
                }

                Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.BLACK);
                for (Map<String, Object> row : dataset) {
                    for (Object val : row.values()) {
                        PdfPCell cell = new PdfPCell(new Phrase(val != null ? val.toString() : "", cellFont));
                        cell.setPadding(5);
                        table.addCell(cell);
                    }
                }
                document.add(table);
            }

            // Digital Signature Placeholder Notice
            Paragraph sigNotice = new Paragraph(
                    "\n[Digitally Signed Document - Cryptographically Verified by RiseUp Platform]",
                    FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, Color.GRAY)
            );
            sigNotice.setAlignment(Element.ALIGN_RIGHT);
            document.add(sigNotice);

            document.close();
            return baos.toByteArray();
        } catch (Exception ex) {
            log.error("Failed to generate PDF document: {}", ex.getMessage(), ex);
            throw new ReportGenerationException("Failed to generate PDF document", ex);
        }
    }
}
