package com.riseup.report.storage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class StorageServiceTests {

    private LocalMockStorageService storageService;

    @BeforeEach
    void setUp() {
        storageService = new LocalMockStorageService();
    }

    @Test
    void testUploadReportAndGeneratePresignedUrl() {
        UUID userId = UUID.randomUUID();
        byte[] payload = "MOCK REPORT CONTENT".getBytes();

        String uri = storageService.uploadReport("riseup-enterprise", userId, "TRADE_HISTORY", "RPT-001", "pdf", payload);
        assertNotNull(uri);
        assertTrue(uri.startsWith("s3://riseup-reports-bucket/"));

        String presignedUrl = storageService.generatePresignedDownloadUrl(uri, 900);
        assertNotNull(presignedUrl);
        assertTrue(presignedUrl.contains("expires="));

        assertTrue(storageService.verifyHealth());
    }
}
