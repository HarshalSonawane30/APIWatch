package com.apiwatch.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

@Entity
@Table(name = "API_TAG_MAPPING")
public class ApiTagMapping {

    @EmbeddedId
    private ApiTagMappingId id;

    @MapsId("apiId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "API_ID", nullable = false)
    private MonitoredApi monitoredApi;

    @MapsId("tagId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TAG_ID", nullable = false)
    private ApiTag apiTag;

    public ApiTagMappingId getId() { return id; }
    public void setId(ApiTagMappingId id) { this.id = id; }
    public MonitoredApi getMonitoredApi() { return monitoredApi; }
    public void setMonitoredApi(MonitoredApi monitoredApi) { this.monitoredApi = monitoredApi; }
    public ApiTag getApiTag() { return apiTag; }
    public void setApiTag(ApiTag apiTag) { this.apiTag = apiTag; }
}
