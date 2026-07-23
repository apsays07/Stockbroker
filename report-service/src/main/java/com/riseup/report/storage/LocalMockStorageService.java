package com.riseup.report.storage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

@Service
@ConditionalOnProperty(name = "app.s3.enabled", havingValue = "false", matchIfMissing = true)
@Slf4j
public class LocalMockStorageService implements StorageService {

    @Override
    public String uploadReport(String tenantId, UUID userId, String reportType, String reportId, String fileExtension, byte[] payload) {
        LocalDate now = LocalDate.now();
        String storageUri = String.format("s3://riseup-reports-bucket/%s/%s/%s/%d/%02d/%s.%s",
                tenantId, userId, reportType, now.getYear(), now.getMonthValue(), reportId, fileExtension.toLowerCase());
        log.info("LocalMockStorageService: Mock uploaded {} bytes to URI: {}", payload.length, storageUri);
        return storageUri;
    }

    @Override
    public String generatePresignedDownloadUrl(String storageUri, long ttlSeconds) {
        String presignedUrl = "http://localhost:5036/mock-storage/download?uri=" + storageUri + "&expires=" + (System.currentTimeMillis() + (ttlSeconds * 1000));
        log.info("LocalMockStorageService: Generated presigned URL: {}", presignedUrl);
        return presignedUrl;
    }

    @Override
    public void archiveToGlacier(String storageUri) {
        log.info("LocalMockStorageService: Archived storage URI to Glacier tier: {}", storageUri);
    }

    @Override
    public boolean verifyHealth() {
        return true;
    }
}
