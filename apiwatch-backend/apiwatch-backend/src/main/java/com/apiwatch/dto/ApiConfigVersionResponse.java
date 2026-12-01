package com.apiwatch.dto;

import java.time.LocalDateTime;

public class ApiConfigVersionResponse {

    private final Long versionId;
    private final Integer versionNumber;
    private final String configSnapshot;
    private final String changedBy;
    private final LocalDateTime createdAt;

    public ApiConfigVersionResponse(
            Long versionId,
            Integer versionNumber,
            String configSnapshot,
            String changedBy,
            LocalDateTime createdAt
    ) {
        this.versionId = versionId;
        this.versionNumber = versionNumber;
        this.configSnapshot = configSnapshot;
        this.changedBy = changedBy;
        this.createdAt = createdAt;
    }

    public Long getVersionId() { return versionId; }
    public Integer getVersionNumber() { return versionNumber; }
    public String getConfigSnapshot() { return configSnapshot; }
    public String getChangedBy() { return changedBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
