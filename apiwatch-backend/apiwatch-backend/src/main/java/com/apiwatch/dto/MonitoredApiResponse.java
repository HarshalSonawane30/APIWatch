
package com.apiwatch.dto;

import java.time.LocalDateTime;

public class MonitoredApiResponse {

    private Long apiId;
    private String apiName;
    private String apiUrl;
    private String httpMethod;
    private Integer expectedStatus;
    private Integer intervalSeconds;
    private Integer isActive;
    private LocalDateTime createdAt;
    private Integer consecutiveFailureThreshold;

    public MonitoredApiResponse(
            Long apiId,
            String apiName,
            String apiUrl,
            String httpMethod,
            Integer expectedStatus,
            Integer intervalSeconds,
            Integer isActive,
            LocalDateTime createdAt
    ) {
        this.apiId = apiId;
        this.apiName = apiName;
        this.apiUrl = apiUrl;
        this.httpMethod = httpMethod;
        this.expectedStatus = expectedStatus;
        this.intervalSeconds = intervalSeconds;
        this.isActive = isActive;
        this.createdAt = createdAt;
    }

    public MonitoredApiResponse(
            Long apiId,
            String apiName,
            String apiUrl,
            String httpMethod,
            Integer expectedStatus,
            Integer intervalSeconds,
            Integer isActive,
            LocalDateTime createdAt,
            Integer consecutiveFailureThreshold
    ) {
        this(
                apiId,
                apiName,
                apiUrl,
                httpMethod,
                expectedStatus,
                intervalSeconds,
                isActive,
                createdAt
        );
        this.consecutiveFailureThreshold = consecutiveFailureThreshold;
    }

    public Long getApiId() {
        return apiId;
    }

    public String getApiName() {
        return apiName;
    }

    public String getApiUrl() {
        return apiUrl;
    }

    public String getHttpMethod() {
        return httpMethod;
    }

    public Integer getExpectedStatus() {
        return expectedStatus;
    }

    public Integer getIntervalSeconds() {
        return intervalSeconds;
    }

    public Integer getIsActive() {
        return isActive;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Integer getConsecutiveFailureThreshold() {
        return consecutiveFailureThreshold;
    }
}
