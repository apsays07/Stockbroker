package com.riseup.report.generator.excel;

import com.riseup.report.entity.enums.ReportFormat;
import com.riseup.report.entity.enums.ReportType;
import com.riseup.report.exception.ReportGenerationException;
import com.riseup.report.generator.ReportGenerator;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@Slf4j
public class ExcelReportGenerator implements ReportGenerator {

    @Override
    public ReportFormat getFormat() {
        return ReportFormat.EXCEL;
    }

    @Override
    public byte[] generate(ReportType reportType, UUID userId, Instant snapshotTimestamp, List<Map<String, Object>> dataset, String watermarkText) {
        log.info("ExcelReportGenerator: generating Excel workbook for type={}, userId={}", reportType, userId);

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet(reportType.name());

            // Header Style
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.ROYAL_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            if (!dataset.isEmpty()) {
                Map<String, Object> firstRow = dataset.get(0);
                Row headerRow = sheet.createRow(0);
                int colIdx = 0;
                for (String columnName : firstRow.keySet()) {
                    Cell cell = headerRow.createCell(colIdx++);
                    cell.setCellValue(columnName.toUpperCase());
                    cell.setCellStyle(headerStyle);
                }

                int rowIdx = 1;
                for (Map<String, Object> record : dataset) {
                    Row row = sheet.createRow(rowIdx++);
                    int c = 0;
                    for (Object val : record.values()) {
                        Cell cell = row.createCell(c++);
                        if (val instanceof Number num) {
                            cell.setCellValue(num.doubleValue());
                        } else {
                            cell.setCellValue(val != null ? val.toString() : "");
                        }
                    }
                }

                // Auto size columns
                for (int i = 0; i < firstRow.size(); i++) {
                    sheet.autoSizeColumn(i);
                }
            }

            workbook.write(baos);
            return baos.toByteArray();
        } catch (Exception ex) {
            log.error("Failed to generate Excel workbook: {}", ex.getMessage(), ex);
            throw new ReportGenerationException("Failed to generate Excel workbook", ex);
        }
    }
}
