package com.riseup.backend.reports.service;

import java.io.InputStream;
import java.util.UUID;

public interface ReportService {
    InputStream generatePnLReport(UUID userId);
    InputStream generateTaxReport(UUID userId, int financialYear);
}
