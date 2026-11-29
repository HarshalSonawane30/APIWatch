package com.apiwatch.dto;

import java.time.LocalDateTime;

public class ApiHealthResponse {

    private Long apiId;
    private String apiName;
    private String healthStatus;
    private Integer lastHttpStatus;
    private Long responseTimeMs;
    private LocalDateTime lastCheckedAt;
    private String errorMessage;

    public ApiHealthResponse(
            Long apiId,
            String apiName,
            String healthStatus,
            Integer lastHttpStatus,
            Long responseTimeMs,
            LocalDateTime lastCheckedAt,
            String errorMessage
    ) {
        this.apiId = apiId;
        this.apiName = apiName;
        this.healthStatus = healthStatus;
        this.lastHttpStatus = lastHttpStatus;
        this.responseTimeMs = responseTimeMs;
        this.lastCheckedAt = lastCheckedAt;
        this.errorMessage = errorMessage;
    }

    public Long getApiId() {
        return apiId;
    }

    public String getApiName() {
        return apiName;
    }

    public String getHealthStatus() {
        return healthStatus;
    }

    public Integer getLastHttpStatus() {
        return lastHttpStatus;
    }

    public Long getResponseTimeMs() {
        return responseTimeMs;
    }

    public LocalDateTime getLastCheckedAt() {
        return lastCheckedAt;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
