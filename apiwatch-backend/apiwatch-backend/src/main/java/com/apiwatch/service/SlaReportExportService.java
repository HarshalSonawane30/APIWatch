package com.apiwatch.service;

import com.apiwatch.dto.SlaReportResponse;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class SlaReportExportService {

    private final ApiMonitoringService monitoringService;

    public SlaReportExportService(ApiMonitoringService monitoringService) {
        this.monitoringService = monitoringService;
    }

    public String generateCsv(
            Long apiId,
            String email,
            LocalDate startDate,
            LocalDate endDate,
            double targetSla
    ) {
        SlaReportResponse report = monitoringService.getSlaReport(
                apiId,
                email,
                startDate,
                endDate,
                targetSla
        );

        return new StringBuilder()
                .append("API ID,Start Date,End Date,Total Checks,")
                .append("Successful Checks,Failed Checks,")
                .append("Uptime Percentage,Target SLA,SLA Met\n")
                .append(report.getApiId()).append(',')
                .append(report.getStartDate()).append(',')
                .append(report.getEndDate()).append(',')
                .append(report.getTotalChecks()).append(',')
                .append(report.getSuccessfulChecks()).append(',')
                .append(report.getFailedChecks()).append(',')
                .append(report.getUptimePercentage()).append(',')
                .append(report.getTargetSla()).append(',')
                .append(report.isSlaMet()).append('\n')
                .toString();
    }
}
