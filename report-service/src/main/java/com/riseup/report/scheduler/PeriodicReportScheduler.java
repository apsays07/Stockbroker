package com.riseup.report.scheduler;

import com.riseup.report.entity.User;
import com.riseup.report.entity.enums.ReportFormat;
import com.riseup.report.entity.enums.ReportPriority;
import com.riseup.report.entity.enums.ReportType;
import com.riseup.report.repository.UserRepository;
import com.riseup.report.service.ReportService;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class PeriodicReportScheduler {

    private final UserRepository userRepository;
    private final ReportService reportService;

    public PeriodicReportScheduler(UserRepository userRepository, ReportService reportService) {
        this.userRepository = userRepository;
        this.reportService = reportService;
    }

    @Scheduled(cron = "0 0 1 1 * ?") // Runs 1st of every month at 01:00 AM
    @SchedulerLock(name = "PeriodicReportScheduler_generateMonthlyStatements", lockAtMostFor = "15m", lockAtLeastFor = "30s")
    public void generateMonthlyStatements() {
        log.info("PeriodicReportScheduler: starting automated monthly statement generation...");
        List<User> users = userRepository.findAll();
        for (User user : users) {
            try {
                reportService.submitReportJob(user.getId(), ReportType.MONTHLY_STATEMENT, ReportFormat.PDF, ReportPriority.LOW);
            } catch (Exception ex) {
                log.error("Failed to trigger monthly statement for userId={}", user.getId(), ex);
            }
        }
    }
}
