package com.riseup.report.repository;

import com.riseup.report.entity.ReportTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReportTemplateRepository extends JpaRepository<ReportTemplate, Long> {
    Optional<ReportTemplate> findTopByTenantIdAndTemplateKeyAndLocaleAndIsActiveTrueOrderByVersionDesc(
            String tenantId, String templateKey, String locale);

    List<ReportTemplate> findByTemplateKey(String templateKey);
}
