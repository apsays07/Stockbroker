package com.riseup.backend.audit.service;

import com.riseup.backend.audit.domain.AuditActionType;
import com.riseup.backend.audit.domain.AuditLog;
import com.riseup.backend.audit.domain.AuditModule;
import com.riseup.backend.audit.domain.AuditStatus;
import com.riseup.backend.audit.domain.ExecutionCategory;
import com.riseup.backend.audit.dto.AuditFilterRequest;
import com.riseup.backend.audit.dto.AuditLogResponse;
import com.riseup.backend.audit.dto.AuditStatisticsResponse;
import com.riseup.backend.audit.dto.UserActivityCount;
import com.riseup.backend.audit.repository.AuditLogRepository;
import com.riseup.backend.auth.domain.User;
import com.riseup.backend.auth.repository.UserRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import com.riseup.backend.kafka.service.KafkaEventPublisher;
import com.riseup.backend.kafka.event.AuditEvent;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final KafkaEventPublisher kafkaEventPublisher;
    private final int retentionDays;

    @Value("${app.kafka.enabled:false}")
    private boolean kafkaEnabled;

    public AuditServiceImpl(
            AuditLogRepository auditLogRepository,
            UserRepository userRepository,
            KafkaEventPublisher kafkaEventPublisher,
            @Value("${audit.retention-days:365}") int retentionDays) {
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
        this.kafkaEventPublisher = kafkaEventPublisher;
        this.retentionDays = retentionDays;
    }

    @Override
    public void logAction(UUID userId, AuditActionType actionType, String details, String ipAddress) {
        if (kafkaEnabled) {
            User user = userId != null ? userRepository.findById(userId).orElse(null) : null;
            publishAuditEvent(user, actionType, details, ipAddress, "Unknown", "Unknown", "Unknown", "SYSTEM", "N/A", "N/A", 0L, ExecutionCategory.NORMAL, "SYSTEM", userId != null ? userId.toString() : null, null, null, AuditStatus.SUCCESS, null, 200, AuditModule.SYSTEM);
            return;
        }
        AuditLog auditLog = AuditLog.builder()
                .user(userId != null ? userRepository.findById(userId).orElse(null) : null)
                .actionType(actionType)
                .details(details)
                .ipAddress(ipAddress != null ? ipAddress : "127.0.0.1")
                .status(AuditStatus.SUCCESS)
                .build();
        auditLogRepository.save(auditLog);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> getUserAuditLogs(UUID userId) {
        return auditLogRepository.findByUserId(userId);
    }

    @Override
    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logSuccess(
            User user,
            AuditActionType actionType,
            String description,
            String ipAddress,
            String browser,
            String os,
            String deviceName,
            String requestId,
            String endpoint,
            String httpMethod,
            Long executionTimeMs,
            ExecutionCategory executionCategory,
            String entityType,
            String entityId,
            String oldValue,
            String newValue,
            Integer httpStatus,
            AuditModule module) {
        if (kafkaEnabled) {
            publishAuditEvent(user, actionType, description, ipAddress, browser, os, deviceName, requestId, endpoint, httpMethod, executionTimeMs, executionCategory, entityType, entityId, oldValue, newValue, AuditStatus.SUCCESS, null, httpStatus, module);
            return;
        }
        try {
            AuditLog auditLog = AuditLog.builder()
                    .user(user)
                    .actionType(actionType)
                    .description(description)
                    .ipAddress(ipAddress)
                    .browser(browser)
                    .operatingSystem(os)
                    .deviceName(deviceName)
                    .requestId(requestId)
                    .endpoint(endpoint)
                    .httpMethod(httpMethod)
                    .executionTimeMs(executionTimeMs)
                    .executionCategory(executionCategory)
                    .entityType(entityType)
                    .entityId(entityId)
                    .oldValue(oldValue)
                    .newValue(newValue)
                    .status(AuditStatus.SUCCESS)
                    .httpStatus(httpStatus)
                    .module(module)
                    .build();
            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            System.err.println("CRITICAL: Failed to write success audit log: " + e.getMessage());
        }
    }

    @Override
    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logFailure(
            User user,
            AuditActionType actionType,
            String description,
            String ipAddress,
            String browser,
            String os,
            String deviceName,
            String requestId,
            String endpoint,
            String httpMethod,
            Long executionTimeMs,
            ExecutionCategory executionCategory,
            String entityType,
            String entityId,
            String oldValue,
            String newValue,
            String failureReason,
            Integer httpStatus,
            AuditModule module) {
        if (kafkaEnabled) {
            publishAuditEvent(user, actionType, description, ipAddress, browser, os, deviceName, requestId, endpoint, httpMethod, executionTimeMs, executionCategory, entityType, entityId, oldValue, newValue, AuditStatus.FAILED, failureReason, httpStatus, module);
            return;
        }
        try {
            AuditLog auditLog = AuditLog.builder()
                    .user(user)
                    .actionType(actionType)
                    .description(description)
                    .ipAddress(ipAddress)
                    .browser(browser)
                    .operatingSystem(os)
                    .deviceName(deviceName)
                    .requestId(requestId)
                    .endpoint(endpoint)
                    .httpMethod(httpMethod)
                    .executionTimeMs(executionTimeMs)
                    .executionCategory(executionCategory)
                    .entityType(entityType)
                    .entityId(entityId)
                    .oldValue(oldValue)
                    .newValue(newValue)
                    .status(AuditStatus.FAILED)
                    .failureReason(failureReason)
                    .httpStatus(httpStatus)
                    .module(module)
                    .build();
            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            System.err.println("CRITICAL: Failed to write failure audit log: " + e.getMessage());
        }
    }

    private void publishAuditEvent(
            User user,
            AuditActionType actionType,
            String description,
            String ipAddress,
            String browser,
            String os,
            String deviceName,
            String requestId,
            String endpoint,
            String httpMethod,
            Long executionTimeMs,
            ExecutionCategory executionCategory,
            String entityType,
            String entityId,
            String oldValue,
            String newValue,
            AuditStatus status,
            String failureReason,
            Integer httpStatus,
            AuditModule module) {
        AuditEvent event = AuditEvent.builder()
                .userId(user != null ? user.getId() : null)
                .email(user != null ? user.getEmail() : "SYSTEM")
                .eventType("audit.log")
                .actionType(actionType)
                .details(description)
                .description(description)
                .ipAddress(ipAddress)
                .browser(browser)
                .operatingSystem(os)
                .deviceName(deviceName)
                .requestId(requestId)
                .endpoint(endpoint)
                .httpMethod(httpMethod)
                .executionTimeMs(executionTimeMs)
                .executionCategory(executionCategory)
                .entityType(entityType)
                .entityId(entityId)
                .oldValue(oldValue)
                .newValue(newValue)
                .status(status)
                .failureReason(failureReason)
                .httpStatus(httpStatus)
                .module(module)
                .build();
        kafkaEventPublisher.publish(event);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLogResponse> search(AuditFilterRequest filter, Pageable pageable) {
        Specification<AuditLog> spec = getSpecForFilter(filter);
        return auditLogRepository.findAll(spec, pageable).map(this::mapToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public AuditStatisticsResponse getStatistics() {
        long total = auditLogRepository.count();
        long success = auditLogRepository.countByStatus(AuditStatus.SUCCESS);
        long failed = auditLogRepository.countByStatus(AuditStatus.FAILED);
        long loginCount = auditLogRepository.countByActionType(AuditActionType.LOGIN);
        long failedLoginCount = auditLogRepository.countByActionTypeAndStatus(AuditActionType.LOGIN, AuditStatus.FAILED);

        Instant startOfDay = Instant.now().truncatedTo(ChronoUnit.DAYS);
        long ordersToday = auditLogRepository.countByActionTypeAndCreatedAtAfter(AuditActionType.ORDER_PLACED, startOfDay);
        
        List<AuditActionType> walletTypes = List.of(AuditActionType.WALLET_DEPOSIT, AuditActionType.WALLET_WITHDRAW);
        long walletToday = auditLogRepository.countByActionTypeInAndCreatedAtAfter(walletTypes, startOfDay);

        List<Object[]> activeUserData = auditLogRepository.findMostActiveUsers(PageRequest.of(0, 5));
        List<UserActivityCount> activeUsers = activeUserData.stream()
                .map(row -> new UserActivityCount(
                        (UUID) row[0],
                        (String) row[1],
                        (Long) row[2]
                ))
                .collect(Collectors.toList());

        return new AuditStatisticsResponse(total, success, failed, loginCount, failedLoginCount, ordersToday, walletToday, activeUsers);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportCsv(AuditFilterRequest filter) {
        Specification<AuditLog> spec = getSpecForFilter(filter);
        List<AuditLog> logs = auditLogRepository.findAll(spec);

        StringBuilder sb = new StringBuilder();
        sb.append("Timestamp,User,Action,Module,Entity,Status,IP,Browser\n");

        for (AuditLog log : logs) {
            sb.append(escapeCsv(log.getCreatedAt() != null ? log.getCreatedAt().toString() : "")).append(",")
              .append(escapeCsv(log.getUser() != null ? log.getUser().getEmail() : "SYSTEM")).append(",")
              .append(escapeCsv(log.getActionType() != null ? log.getActionType().name() : "")).append(",")
              .append(escapeCsv(log.getModule() != null ? log.getModule().getDisplayName() : "")).append(",")
              .append(escapeCsv(log.getEntityType() != null ? log.getEntityType() : "")).append(",")
              .append(escapeCsv(log.getStatus() != null ? log.getStatus().name() : "")).append(",")
              .append(escapeCsv(log.getIpAddress() != null ? log.getIpAddress() : "")).append(",")
              .append(escapeCsv(log.getBrowser() != null ? log.getBrowser() : "")).append("\n");
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportPdf(AuditFilterRequest filter) {
        Specification<AuditLog> spec = getSpecForFilter(filter);
        List<AuditLog> logs = auditLogRepository.findAll(spec);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4.rotate()); // rotate landscape for more columns
            PdfWriter.getInstance(document, out);
            document.open();

            // Fonts
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.DARK_GRAY);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
            Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.BLACK);

            // Title
            Paragraph title = new Paragraph("RiseUp Platform Audit Logs", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            // Summary Info
            Paragraph summary = new Paragraph("Generated At: " + Instant.now().toString() + " | Total Records: " + logs.size());
            summary.setAlignment(Element.ALIGN_LEFT);
            summary.setSpacingAfter(15);
            document.add(summary);

            // Table with columns
            PdfPTable table = new PdfPTable(8);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{2.5f, 2.5f, 2.0f, 1.5f, 1.5f, 1.0f, 1.5f, 1.5f});

            // Table headers
            String[] headers = {"Timestamp", "User", "Action", "Module", "Entity", "Status", "IP Address", "Browser"};
            for (String header : headers) {
                PdfPCell headerCell = new PdfPCell(new Phrase(header, headerFont));
                headerCell.setBackgroundColor(Color.BLUE);
                headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                headerCell.setPadding(5);
                table.addCell(headerCell);
            }

            // Table data
            for (AuditLog log : logs) {
                table.addCell(new PdfPCell(new Phrase(log.getCreatedAt() != null ? log.getCreatedAt().toString() : "", cellFont)));
                table.addCell(new PdfPCell(new Phrase(log.getUser() != null ? log.getUser().getEmail() : "SYSTEM", cellFont)));
                table.addCell(new PdfPCell(new Phrase(log.getActionType() != null ? log.getActionType().name() : "", cellFont)));
                table.addCell(new PdfPCell(new Phrase(log.getModule() != null ? log.getModule().getDisplayName() : "", cellFont)));
                table.addCell(new PdfPCell(new Phrase(log.getEntityType() != null ? log.getEntityType() : "", cellFont)));
                table.addCell(new PdfPCell(new Phrase(log.getStatus() != null ? log.getStatus().name() : "", cellFont)));
                table.addCell(new PdfPCell(new Phrase(log.getIpAddress() != null ? log.getIpAddress() : "", cellFont)));
                table.addCell(new PdfPCell(new Phrase(log.getBrowser() != null ? log.getBrowser() : "", cellFont)));
            }

            document.add(table);
            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF audit logs report", e);
        }
    }

    @Override
    public void cleanupOldAuditLogs() {
        Instant cutoff = Instant.now().minus(retentionDays, ChronoUnit.DAYS);
        auditLogRepository.deleteLogsBefore(cutoff);
    }

    private Specification<AuditLog> getSpecForFilter(AuditFilterRequest filter) {
        Specification<AuditLog> spec = Specification.where(null);
        if (filter != null) {
            if (filter.email() != null && !filter.email().isBlank()) {
                spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("user").get("email")), "%" + filter.email().toLowerCase() + "%"));
            }
            if (filter.actionType() != null && !filter.actionType().isBlank()) {
                try {
                    AuditActionType action = AuditActionType.valueOf(filter.actionType());
                    spec = spec.and((root, query, cb) -> cb.equal(root.get("actionType"), action));
                } catch (IllegalArgumentException ignored) {}
            }
            if (filter.entityType() != null && !filter.entityType().isBlank()) {
                spec = spec.and((root, query, cb) -> cb.equal(root.get("entityType"), filter.entityType()));
            }
            if (filter.status() != null && !filter.status().isBlank()) {
                try {
                    AuditStatus status = AuditStatus.valueOf(filter.status());
                    spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
                } catch (IllegalArgumentException ignored) {}
            }
            if (filter.ipAddress() != null && !filter.ipAddress().isBlank()) {
                spec = spec.and((root, query, cb) -> cb.equal(root.get("ipAddress"), filter.ipAddress()));
            }
            if (filter.requestId() != null && !filter.requestId().isBlank()) {
                spec = spec.and((root, query, cb) -> cb.equal(root.get("requestId"), filter.requestId()));
            }
            if (filter.startDate() != null) {
                spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("createdAt"), filter.startDate()));
            }
            if (filter.endDate() != null) {
                spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("createdAt"), filter.endDate()));
            }
        }
        return spec;
    }

    private AuditLogResponse mapToResponse(AuditLog log) {
        return new AuditLogResponse(
                log.getId(),
                log.getUser() != null ? log.getUser().getId() : null,
                log.getUser() != null ? log.getUser().getEmail() : "SYSTEM",
                log.getActionType().name(),
                log.getDetails(),
                log.getDescription(),
                log.getIpAddress(),
                log.getBrowser(),
                log.getOperatingSystem(),
                log.getDeviceName(),
                log.getRequestId(),
                log.getEndpoint(),
                log.getHttpMethod(),
                log.getExecutionTimeMs(),
                log.getExecutionCategory() != null ? log.getExecutionCategory().name() : null,
                log.getEntityType(),
                log.getEntityId(),
                log.getOldValue(),
                log.getNewValue(),
                log.getStatus() != null ? log.getStatus().name() : null,
                log.getFailureReason(),
                log.getHttpStatus(),
                log.getModule() != null ? log.getModule().getDisplayName() : null,
                log.getCreatedAt()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AuditLogResponse getById(Long id) {
        AuditLog log = auditLogRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Audit log not found with id: " + id));
        return mapToResponse(log);
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
