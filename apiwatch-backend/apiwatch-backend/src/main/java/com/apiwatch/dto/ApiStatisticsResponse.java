package com.apiwatch.dto;

public class ApiStatisticsResponse {

    private Long apiId;
    private Long totalChecks;
    private Long successfulChecks;
    private Long failedChecks;
    private double uptimePercentage;

    public ApiStatisticsResponse(
            Long apiId,
            Long totalChecks,
            Long successfulChecks,
            Long failedChecks,
            double uptimePercentage
    ) {
        this.apiId = apiId;
        this.totalChecks = totalChecks;
        this.successfulChecks = successfulChecks;
        this.failedChecks = failedChecks;
        this.uptimePercentage = uptimePercentage;
    }

    public Long getApiId() {
        return apiId;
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
}
