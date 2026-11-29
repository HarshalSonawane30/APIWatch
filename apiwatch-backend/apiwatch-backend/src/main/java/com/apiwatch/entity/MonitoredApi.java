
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

    @Column(name = "HTTP_METHOD", nullable = false, length = 10)
    private String httpMethod = "GET";

    @Column(name = "EXPECTED_STATUS", nullable = false)
    private Integer expectedStatus = 200;

    @Column(name = "INTERVAL_SECONDS", nullable = false)
    private Integer intervalSeconds = 60;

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
