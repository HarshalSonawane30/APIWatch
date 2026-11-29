package com.apiwatch.dto;

public class DashboardStatisticsResponse {

    private Long totalApis;
    private Long activeApis;
    private Long inactiveApis;
    private Long totalChecks;
    private Long successfulChecks;
    private Long failedChecks;
    private double uptimePercentage;
    private double averageResponseTimeMs;
    private long failedChecksLast24Hours;

    public DashboardStatisticsResponse(
            Long totalApis,
            Long activeApis,
            Long inactiveApis,
            Long totalChecks,
            Long successfulChecks,
            Long failedChecks,
            double uptimePercentage,
            double averageResponseTimeMs,
            long failedChecksLast24Hours
    ) {
        this.totalApis = totalApis;
        this.activeApis = activeApis;
        this.inactiveApis = inactiveApis;
        this.totalChecks = totalChecks;
        this.successfulChecks = successfulChecks;
        this.failedChecks = failedChecks;
        this.uptimePercentage = uptimePercentage;
        this.averageResponseTimeMs = averageResponseTimeMs;
        this.failedChecksLast24Hours = failedChecksLast24Hours;
    }

    public Long getTotalApis() {
        return totalApis;
    }

    public Long getActiveApis() {
        return activeApis;
    }

    public Long getInactiveApis() {
        return inactiveApis;
    }

    public Long getTotalChecks() {
        return totalChecks;
    }

    public Long getSuccessfulChecks() {
        return successfulChecks;
    }

    public Long getFailedChecks() {
        return failedChecks;
    }

    public double getUptimePercentage() {
        return uptimePercentage;
    }

    public double getAverageResponseTimeMs() {
        return averageResponseTimeMs;
    }

    public long getFailedChecksLast24Hours() {
        return failedChecksLast24Hours;
    }
}
