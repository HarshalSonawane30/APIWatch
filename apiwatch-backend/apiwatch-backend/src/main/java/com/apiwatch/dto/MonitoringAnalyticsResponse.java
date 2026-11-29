package com.apiwatch.dto;

public class MonitoringAnalyticsResponse {

    private long totalChecks;
    private long successfulChecks;
    private long failedChecks;
    private double successPercentage;
    private double failurePercentage;
    private double averageResponseTimeMs;

    public MonitoringAnalyticsResponse(
            long totalChecks,
            long successfulChecks,
            long failedChecks,
            double successPercentage,
            double failurePercentage,
            double averageResponseTimeMs
    ) {
        this.totalChecks = totalChecks;
        this.successfulChecks = successfulChecks;
        this.failedChecks = failedChecks;
        this.successPercentage = successPercentage;
        this.failurePercentage = failurePercentage;
        this.averageResponseTimeMs = averageResponseTimeMs;
    }

    public long getTotalChecks() {
        return totalChecks;
    }

    public long getSuccessfulChecks() {
        return successfulChecks;
    }

    public long getFailedChecks() {
        return failedChecks;
    }

    public double getSuccessPercentage() {
        return successPercentage;
    }

    public double getFailurePercentage() {
        return failurePercentage;
    }

    public double getAverageResponseTimeMs() {
        return averageResponseTimeMs;
    }
}
