package com.apiwatch.dto;

import java.time.LocalDateTime;

public class ApiIncidentResponse {

    private Long incidentId;
    private Long apiId;
    private String apiName;
    private String incidentTitle;
    private String description;
    private String status;
    private LocalDateTime startedAt;
    private LocalDateTime resolvedAt;
    private String severity;
    private Integer priority;
    private String acknowledgedBy;
    private LocalDateTime acknowledgedAt;

    public ApiIncidentResponse(
            Long incidentId,
            Long apiId,
            String apiName,
            String incidentTitle,
            String description,
            String status,
            LocalDateTime startedAt,
            LocalDateTime resolvedAt,
            String severity,
            Integer priority,
            String acknowledgedBy,
            LocalDateTime acknowledgedAt
    ) {
        this.incidentId = incidentId;
        this.apiId = apiId;
        this.apiName = apiName;
        this.incidentTitle = incidentTitle;
        this.description = description;
        this.status = status;
        this.startedAt = startedAt;
        this.resolvedAt = resolvedAt;
        this.severity = severity;
        this.priority = priority;
        this.acknowledgedBy = acknowledgedBy;
        this.acknowledgedAt = acknowledgedAt;
    }

    public Long getIncidentId() {
        return incidentId;
    }

    public Long getApiId() {
        return apiId;
    }

    public String getApiName() {
        return apiName;
    }

    public String getIncidentTitle() {
        return incidentTitle;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public String getSeverity() {
        return severity;
    }

    public Integer getPriority() {
        return priority;
    }

    public String getAcknowledgedBy() {
        return acknowledgedBy;
    }

    public LocalDateTime getAcknowledgedAt() {
        return acknowledgedAt;
    }
}
