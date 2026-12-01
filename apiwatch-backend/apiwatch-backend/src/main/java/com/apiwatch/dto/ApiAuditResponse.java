package com.apiwatch.dto;

import java.time.LocalDateTime;

public class ApiAuditResponse {

    private final Long auditId;
    private final Long apiId;
    private final String userEmail;
    private final String action;
    private final String details;
    private final LocalDateTime createdAt;

    public ApiAuditResponse(
            Long auditId,
            Long apiId,
            String userEmail,
            String action,
            String details,
            LocalDateTime createdAt
    ) {
        this.auditId = auditId;
        this.apiId = apiId;
        this.userEmail = userEmail;
        this.action = action;
        this.details = details;
        this.createdAt = createdAt;
    }

    public Long getAuditId() {
        return auditId;
    }

    public Long getApiId() {
        return apiId;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public String getAction() {
        return action;
    }

    public String getDetails() {
        return details;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
