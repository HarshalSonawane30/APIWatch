package com.apiwatch.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class ApiTagMappingId implements Serializable {

    @Column(name = "API_ID")
    private Long apiId;

    @Column(name = "TAG_ID")
    private Long tagId;

    public ApiTagMappingId() {
    }

    public ApiTagMappingId(Long apiId, Long tagId) {
        this.apiId = apiId;
        this.tagId = tagId;
    }

    public Long getApiId() { return apiId; }
    public Long getTagId() { return tagId; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ApiTagMappingId that)) return false;
        return Objects.equals(apiId, that.apiId)
                && Objects.equals(tagId, that.tagId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(apiId, tagId);
    }
}
