package com.riseup.report.generator;

import com.riseup.report.entity.enums.ReportFormat;
import com.riseup.report.entity.enums.ReportType;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface ReportGenerator {
    ReportFormat getFormat();
    byte[] generate(ReportType reportType, UUID userId, Instant snapshotTimestamp, List<Map<String, Object>> dataset, String watermarkText);
}
