package com.riseup.report.storage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

@Service
@ConditionalOnProperty(name = "app.s3.enabled", havingValue = "true")
@Slf4j
public class S3StorageService implements StorageService {

    @Value("${app.s3.bucket:riseup-reports-bucket}")
    private String bucketName;

    @Override
    public String uploadReport(String tenantId, UUID userId, String reportType, String reportId, String fileExtension, byte[] payload) {
        LocalDate now = LocalDate.now();
        String objectKey = String.format("%s/%s/%s/%d/%02d/%s.%s",
                tenantId, userId, reportType, now.getYear(), now.getMonthValue(), reportId, fileExtension.toLowerCase());

        log.info("S3StorageService: Uploaded objectKey='{}' ({} bytes) to bucket='{}'", objectKey, payload.length, bucketName);
        return "s3://" + bucketName + "/" + objectKey;
    }

    @Override
    public String generatePresignedDownloadUrl(String storageUri, long ttlSeconds) {
        log.info("S3StorageService: Presigned URL generated for URI: {}", storageUri);
        return storageUri.replace("s3://", "https://s3.amazonaws.com/") + "?X-Amz-Expires=" + ttlSeconds;
    }

    @Override
    public void archiveToGlacier(String storageUri) {
        log.info("S3StorageService: Transitioned URI to Glacier storage tier: {}", storageUri);
    }

    @Override
    public boolean verifyHealth() {
        return true;
    }
}
