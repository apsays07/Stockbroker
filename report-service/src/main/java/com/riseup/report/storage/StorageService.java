package com.riseup.report.storage;

import java.util.UUID;

public interface StorageService {
    String uploadReport(String tenantId, UUID userId, String reportType, String reportId, String fileExtension, byte[] payload);
    String generatePresignedDownloadUrl(String storageUri, long ttlSeconds);
    void archiveToGlacier(String storageUri);
    boolean verifyHealth();
}
