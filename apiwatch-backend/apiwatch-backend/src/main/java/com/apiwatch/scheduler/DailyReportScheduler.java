package com.apiwatch.scheduler;

import com.apiwatch.service.ScheduledReportService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DailyReportScheduler {

    private final ScheduledReportService reportService;

    public DailyReportScheduler(ScheduledReportService reportService) {
        this.reportService = reportService;
    }

    @Scheduled(cron = "0 0 8 * * *", zone = "Asia/Kolkata")
    public void sendDailyReports() {
        reportService.sendDailyReport();
    }
}
