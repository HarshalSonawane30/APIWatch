
package com.apiwatch.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "MONITORED_APIS")
public class MonitoredApi {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "monitored_api_seq"
    )
    @SequenceGenerator(
            name = "monitored_api_seq",
            sequenceName = "SEQ_MONITORED_APIS",
            allocationSize = 1
    )
    @Column(name = "API_ID")
    private Long apiId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID", nullable = false)
    private User user;

    @Column(name = "API_NAME", nullable = false, length = 150)
    private String apiName;

    @Column(name = "API_URL", nullable = false, length = 2000)
    private String apiUrl;

    @Lob
    @Column(name = "REQUEST_HEADERS")
    private String requestHeaders;

    @Lob
    @Column(name = "REQUEST_BODY")
    private String requestBody;

    @Column(name = "HTTP_METHOD", nullable = false, length = 10)
    private String httpMethod = "GET";

    @Column(name = "EXPECTED_STATUS", nullable = false)
    private Integer expectedStatus = 200;

    @Column(name = "INTERVAL_SECONDS", nullable = false)
    private Integer intervalSeconds = 60;

    @Column(name = "TIMEOUT_SECONDS", nullable = false)
    private Integer timeoutSeconds = 10;

    @Column(name = "RETRY_ATTEMPTS", nullable = false)
    private Integer retryAttempts = 2;

    @Column(name = "EXPECTED_RESPONSE_TEXT", length = 1000)
    private String expectedResponseText;

    @Column(name = "EXPECTED_JSON_PATH", length = 500)
    private String expectedJsonPath;

    @Column(name = "EXPECTED_JSON_VALUE", length = 1000)
    private String expectedJsonValue;

    @Column(name = "MAX_RESPONSE_TIME_MS", nullable = false)
    private Long maxResponseTimeMs = 3000L;

    @Column(name = "ALERT_ENABLED", nullable = false)
    private Integer alertEnabled = 1;

    @Column(name = "CONSECUTIVE_FAILURE_THRESHOLD", nullable = false)
    private Integer consecutiveFailureThreshold = 3;

    @Enumerated(EnumType.STRING)
    @Column(name = "AUTH_TYPE", length = 30)
    private ApiAuthType authType = ApiAuthType.NONE;

    @Column(name = "AUTH_USERNAME", length = 255)
    private String authUsername;

    @Lob
    @Column(name = "AUTH_SECRET")
    private String authSecret;

    @Column(name = "AUTH_HEADER_NAME", length = 150)
    private String authHeaderName;

    @Column(name = "IS_ACTIVE", nullable = false)
    private Integer isActive = 1;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    public MonitoredApi() {
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getApiId() {
        return apiId;
    }

    public void setApiId(Long apiId) {
        this.apiId = apiId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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

    public Integer getIsActive() {
        return isActive;
    }

    public void setIsActive(Integer isActive) {
        this.isActive = isActive;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
