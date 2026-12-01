package com.apiwatch.dto;

import java.time.LocalDateTime;

public class ApiTagResponse {

    private final Long tagId;
    private final String tagName;
    private final LocalDateTime createdAt;

    public ApiTagResponse(Long tagId, String tagName, LocalDateTime createdAt) {
        this.tagId = tagId;
        this.tagName = tagName;
        this.createdAt = createdAt;
    }

    public Long getTagId() { return tagId; }
    public String getTagName() { return tagName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
