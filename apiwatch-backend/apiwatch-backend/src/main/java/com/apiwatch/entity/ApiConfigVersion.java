package com.apiwatch.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "API_CONFIG_VERSIONS",
        uniqueConstraints = @UniqueConstraint(
                name = "UK_API_VERSION",
                columnNames = {"API_ID", "VERSION_NUMBER"}
        )
)
public class ApiConfigVersion {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "api_config_version_seq"
    )
    @SequenceGenerator(
            name = "api_config_version_seq",
            sequenceName = "SEQ_API_CONFIG_VERSIONS",
            allocationSize = 1
    )
    @Column(name = "VERSION_ID")
    private Long versionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "API_ID", nullable = false)
    private MonitoredApi monitoredApi;

    @Column(name = "VERSION_NUMBER", nullable = false)
    private Integer versionNumber;

    @Lob
    @Column(name = "CONFIG_SNAPSHOT", nullable = false)
    private String configSnapshot;

    @Column(name = "CHANGED_BY", nullable = false, length = 150)
    private String changedBy;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getVersionId() { return versionId; }
    public MonitoredApi getMonitoredApi() { return monitoredApi; }
    public void setMonitoredApi(MonitoredApi monitoredApi) { this.monitoredApi = monitoredApi; }
    public Integer getVersionNumber() { return versionNumber; }
    public void setVersionNumber(Integer versionNumber) { this.versionNumber = versionNumber; }
    public String getConfigSnapshot() { return configSnapshot; }
    public void setConfigSnapshot(String configSnapshot) { this.configSnapshot = configSnapshot; }
    public String getChangedBy() { return changedBy; }
    public void setChangedBy(String changedBy) { this.changedBy = changedBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
