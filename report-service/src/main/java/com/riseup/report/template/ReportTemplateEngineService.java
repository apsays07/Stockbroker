package com.riseup.report.template;

import com.riseup.report.entity.ReportTemplate;
import com.riseup.report.repository.ReportTemplateRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ReportTemplateEngineService {

    private final ReportTemplateRepository templateRepository;

    public ReportTemplateEngineService(ReportTemplateRepository templateRepository) {
        this.templateRepository = templateRepository;
    }

    @Cacheable(value = "report_templates", key = "#tenantId + ':' + #templateKey + ':' + #locale")
    public ReportTemplate getActiveTemplate(String tenantId, String templateKey, String locale) {
        log.debug("Fetching active report template: tenantId={}, key={}, locale={}", tenantId, templateKey, locale);
        return templateRepository
                .findTopByTenantIdAndTemplateKeyAndLocaleAndIsActiveTrueOrderByVersionDesc(tenantId, templateKey, locale)
                .orElseGet(() -> templateRepository
                        .findTopByTenantIdAndTemplateKeyAndLocaleAndIsActiveTrueOrderByVersionDesc(tenantId, templateKey, "en_US")
                        .orElseGet(() -> ReportTemplate.builder()
                                .templateKey(templateKey)
                                .watermarkText("RISEUP CONFIDENTIAL")
                                .build()));
    }
}
