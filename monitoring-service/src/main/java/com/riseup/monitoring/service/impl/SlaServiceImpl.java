package com.riseup.monitoring.service.impl;

import com.riseup.monitoring.audit.MonitoringAuditService;
import com.riseup.monitoring.dto.SlaRecordDTO;
import com.riseup.monitoring.entity.SlaRecord;
import com.riseup.monitoring.repository.SlaRecordRepository;
import com.riseup.monitoring.service.SlaService;
import com.riseup.monitoring.sla.SlaEvaluatorEngine;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SlaServiceImpl implements SlaService {

    private final SlaRecordRepository slaRepository;
    private final SlaEvaluatorEngine slaEvaluator;
    private final MonitoringAuditService auditService;

    public SlaServiceImpl(SlaRecordRepository slaRepository, SlaEvaluatorEngine slaEvaluator, MonitoringAuditService auditService) {
        this.slaRepository = slaRepository;
        this.slaEvaluator = slaEvaluator;
        this.auditService = auditService;
    }

    @Override
    public List<SlaRecordDTO> getSlaRecordsByService(String serviceName) {
        return slaRepository.findByServiceNameOrderByPeriodStartDesc(serviceName)
                .stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public SlaRecordDTO recalculateSla(String serviceName, String performedBy) {
        SlaRecord record = slaEvaluator.evaluateSla(serviceName, 10000L, 2L, 45.0, 120.0);
        auditService.logAction("SlaRecord", record.getId().toString(), "RECALCULATE_SLA", performedBy, "Recalculated SLA for " + serviceName);
        return mapToDTO(record);
    }

    private SlaRecordDTO mapToDTO(SlaRecord r) {
        return new SlaRecordDTO(r.getServiceName(), r.getPeriodStart(), r.getPeriodEnd(), r.getAvailabilityPct(),
                r.getP95LatencyMs(), r.getP99LatencyMs(), r.getErrorRatePct(), r.getSlaMet());
    }
}
