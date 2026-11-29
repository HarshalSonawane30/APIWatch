package com.apiwatch.dto;

import java.time.LocalDate;

public class DailyMonitoringAnalyticsResponse {

    private final LocalDate date;
    private final long totalChecks;
    private final long successfulChecks;
    private final long failedChecks;
    private final double averageResponseTimeMs;

    public DailyMonitoringAnalyticsResponse(
            LocalDate date,
            long totalChecks,
            long successfulChecks,
            long failedChecks,
            double averageResponseTimeMs
    ) {
        this.date = date;
        this.totalChecks = totalChecks;
        this.successfulChecks = successfulChecks;
        this.failedChecks = failedChecks;
        this.averageResponseTimeMs = averageResponseTimeMs;
    }

    public LocalDate getDate() { return date; }
    public long getTotalChecks() { return totalChecks; }
    public long getSuccessfulChecks() { return successfulChecks; }
    public long getFailedChecks() { return failedChecks; }
    public double getAverageResponseTimeMs() { return averageResponseTimeMs; }
}
