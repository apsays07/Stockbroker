package com.riseup.report.generator.csv;

import com.riseup.report.entity.enums.ReportFormat;
import com.riseup.report.entity.enums.ReportType;
import com.riseup.report.exception.ReportGenerationException;
import com.riseup.report.generator.ReportGenerator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@Slf4j
public class CsvReportGenerator implements ReportGenerator {

    @Override
    public ReportFormat getFormat() {
        return ReportFormat.CSV;
    }

    @Override
    public byte[] generate(ReportType reportType, UUID userId, Instant snapshotTimestamp, List<Map<String, Object>> dataset, String watermarkText) {
        log.info("CsvReportGenerator: generating CSV export for type={}, userId={}", reportType, userId);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             OutputStreamWriter writer = new OutputStreamWriter(baos, StandardCharsets.UTF_8)) {

            if (!dataset.isEmpty()) {
                Map<String, Object> firstRow = dataset.get(0);
                String[] headers = firstRow.keySet().toArray(new String[0]);

                CSVFormat csvFormat = CSVFormat.DEFAULT.builder()
                        .setHeader(headers)
                        .setSkipHeaderRecord(false)
                        .build();

                try (CSVPrinter printer = new CSVPrinter(writer, csvFormat)) {
                    for (Map<String, Object> record : dataset) {
                        List<Object> values = new ArrayList<>(record.values());
                        printer.printRecord(values);
                    }
                    printer.flush();
                }
            }

            return baos.toByteArray();
        } catch (Exception ex) {
            log.error("Failed to generate CSV export: {}", ex.getMessage(), ex);
            throw new ReportGenerationException("Failed to generate CSV export", ex);
        }
    }
}
