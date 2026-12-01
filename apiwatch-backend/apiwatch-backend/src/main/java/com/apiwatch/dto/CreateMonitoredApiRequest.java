
package com.apiwatch.dto;

import com.apiwatch.entity.ApiAuthType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CreateMonitoredApiRequest {

    @NotBlank(message = "API name is required")
    @Size(max = 150, message = "API name cannot exceed 150 characters")
    private String apiName;

    @NotBlank(message = "API URL is required")
    @Size(max = 2000, message = "API URL cannot exceed 2000 characters")
    @Pattern(
            regexp = "^https?://.+",
            message = "API URL must start with http:// or https://"
    )
    private String apiUrl;

    @NotBlank(message = "HTTP method is required")
    @Pattern(
            regexp = "GET|POST|PUT|PATCH|DELETE|HEAD|OPTIONS",
            message = "Invalid HTTP method"
    )
    private String httpMethod = "GET";

    @NotNull(message = "Expected status is required")
    @Min(value = 100, message = "Status must be at least 100")
    @Max(value = 599, message = "Status cannot exceed 599")
    private Integer expectedStatus = 200;

    @NotNull(message = "Monitoring interval is required")
    @Min(value = 10, message = "Minimum interval is 10 seconds")
    @Max(value = 86400, message = "Maximum interval is 86400 seconds")
    private Integer intervalSeconds = 60;

    @NotNull
    @Min(1)
    @Max(120)
    private Integer timeoutSeconds = 10;

    @NotNull
    @Min(0)
    @Max(5)
    private Integer retryAttempts = 2;

    private String requestHeaders;

    private String requestBody;

    @Size(max = 1000)
    private String expectedResponseText;

    @Size(max = 500)
    private String expectedJsonPath;

    @Size(max = 1000)
    private String expectedJsonValue;

    @NotNull
    @Min(100)
    @Max(120000)
    private Long maxResponseTimeMs = 3000L;

    @NotNull
    @Min(0)
    @Max(1)
    private Integer alertEnabled = 1;

    @NotNull
    @Min(1)
    @Max(20)
    private Integer consecutiveFailureThreshold = 3;

    private ApiAuthType authType = ApiAuthType.NONE;

    private String authUsername;

    private String authSecret;

    private String authHeaderName;

    public CreateMonitoredApiRequest() {
    }

    public String getApiName() {
        return apiName;
    }

    public void setApiName(String apiName) {
        this.apiName = apiName;
    }

    public String getApiUrl() {
        return apiUrl;
    }

    public void setApiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    public String getHttpMethod() {
        return httpMethod;
    }

    public void setHttpMethod(String httpMethod) {
        this.httpMethod = httpMethod;
    }

    public Integer getExpectedStatus() {
        return expectedStatus;
    }

    public void setExpectedStatus(Integer expectedStatus) {
        this.expectedStatus = expectedStatus;
    }

    public Integer getIntervalSeconds() {
        return intervalSeconds;
    }

    public void setIntervalSeconds(Integer intervalSeconds) {
        this.intervalSeconds = intervalSeconds;
    }

    public Integer getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public void setTimeoutSeconds(Integer timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }

    public Integer getRetryAttempts() {
        return retryAttempts;
    }

    public void setRetryAttempts(Integer retryAttempts) {
        this.retryAttempts = retryAttempts;
    }

    public String getRequestHeaders() {
        return requestHeaders;
    }

    public void setRequestHeaders(String requestHeaders) {
        this.requestHeaders = requestHeaders;
    }

    public String getRequestBody() {
        return requestBody;
    }

    public void setRequestBody(String requestBody) {
        this.requestBody = requestBody;
    }

    public String getExpectedResponseText() {
        return expectedResponseText;
    }

    public void setExpectedResponseText(String expectedResponseText) {
        this.expectedResponseText = expectedResponseText;
    }

    public String getExpectedJsonPath() {
        return expectedJsonPath;
    }

    public void setExpectedJsonPath(String expectedJsonPath) {
        this.expectedJsonPath = expectedJsonPath;
    }

    public String getExpectedJsonValue() {
        return expectedJsonValue;
    }

    public void setExpectedJsonValue(String expectedJsonValue) {
        this.expectedJsonValue = expectedJsonValue;
    }

    public Long getMaxResponseTimeMs() {
        return maxResponseTimeMs;
    }

    public void setMaxResponseTimeMs(Long maxResponseTimeMs) {
        this.maxResponseTimeMs = maxResponseTimeMs;
    }

    public Integer getAlertEnabled() {
        return alertEnabled;
    }

    public void setAlertEnabled(Integer alertEnabled) {
        this.alertEnabled = alertEnabled;
    }

    public Integer getConsecutiveFailureThreshold() {
        return consecutiveFailureThreshold;
    }

    public void setConsecutiveFailureThreshold(Integer consecutiveFailureThreshold) {
        this.consecutiveFailureThreshold = consecutiveFailureThreshold;
    }

    public ApiAuthType getAuthType() {
        return authType;
    }

    public void setAuthType(ApiAuthType authType) {
        this.authType = authType;
    }

    public String getAuthUsername() {
        return authUsername;
    }

    public void setAuthUsername(String authUsername) {
        this.authUsername = authUsername;
    }

    public String getAuthSecret() {
        return authSecret;
    }

    public void setAuthSecret(String authSecret) {
        this.authSecret = authSecret;
    }

    public String getAuthHeaderName() {
        return authHeaderName;
    }

    public void setAuthHeaderName(String authHeaderName) {
        this.authHeaderName = authHeaderName;
    }
}
