package com.apiwatch.dto;

public class ApiResponseTimeStatistics {

    private Long apiId;
    private Long totalSamples;
    private Double averageResponseTimeMs;
    private Long minimumResponseTimeMs;
    private Long maximumResponseTimeMs;

    public ApiResponseTimeStatistics(
            Long apiId,
            Long totalSamples,
            Double averageResponseTimeMs,
            Long minimumResponseTimeMs,
            Long maximumResponseTimeMs
    ) {
        this.apiId = apiId;
        this.totalSamples = totalSamples;
        this.averageResponseTimeMs = averageResponseTimeMs;
        this.minimumResponseTimeMs = minimumResponseTimeMs;
        this.maximumResponseTimeMs = maximumResponseTimeMs;
    }

    public Long getApiId() {
        return apiId;
    }

    public Long getTotalSamples() {
        return totalSamples;
    }

    public Double getAverageResponseTimeMs() {
        return averageResponseTimeMs;
    }

    public Long getMinimumResponseTimeMs() {
        return minimumResponseTimeMs;
    }

    public Long getMaximumResponseTimeMs() {
        return maximumResponseTimeMs;
    }
}
