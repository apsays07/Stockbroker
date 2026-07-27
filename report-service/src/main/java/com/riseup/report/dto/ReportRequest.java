package com.riseup.report.dto;

import com.riseup.report.entity.enums.ReportFormat;
import com.riseup.report.entity.enums.ReportPriority;
import com.riseup.report.entity.enums.ReportType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportRequest {

    @NotNull(message = "reportType is required")
    private ReportType reportType;

    @NotNull(message = "format is required")
    private ReportFormat format;

    private ReportPriority priority = ReportPriority.NORMAL;
}
