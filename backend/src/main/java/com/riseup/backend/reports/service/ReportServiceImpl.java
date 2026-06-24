package com.riseup.backend.reports.service;

import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.UUID;

@Service
public class ReportServiceImpl implements ReportService {

    @Override
    public InputStream generatePnLReport(UUID userId) {
        return null;
    }

    @Override
    public InputStream generateTaxReport(UUID userId, int financialYear) {
        return null;
    }
}
