package com.apiwatch.dto;

import java.time.LocalDate;

public class SlaReportResponse {

    private final Long apiId;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final long totalChecks;
    private final long successfulChecks;
    private final long failedChecks;
    private final double uptimePercentage;
    private final double targetSla;
    private final boolean slaMet;

    public SlaReportResponse(
            Long apiId,
            LocalDate startDate,
            LocalDate endDate,
            long totalChecks,
            long successfulChecks,
            long failedChecks,
            double uptimePercentage,
            double targetSla,
            boolean slaMet
    ) {
        this.apiId = apiId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalChecks = totalChecks;
        this.successfulChecks = successfulChecks;
        this.failedChecks = failedChecks;
        this.uptimePercentage = uptimePercentage;
        this.targetSla = targetSla;
        this.slaMet = slaMet;
    }

    public Long getApiId() {
        return apiId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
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

    public double getUptimePercentage() {
        return uptimePercentage;
    }

    public double getTargetSla() {
        return targetSla;
    }

    public boolean isSlaMet() {
        return slaMet;
    }
}
