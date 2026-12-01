package com.apiwatch.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "USER_NOTIFICATION_PREFERENCES")
public class UserNotificationPreference {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "notification_seq"
    )
    @SequenceGenerator(
            name = "notification_seq",
            sequenceName = "SEQ_NOTIFICATION_PREFERENCES",
            allocationSize = 1
    )
    @Column(name = "PREFERENCE_ID")
    private Long preferenceId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID", nullable = false, unique = true)
    private User user;

    @Column(name = "FAILURE_EMAIL", nullable = false)
    private Integer failureEmail = 1;

    @Column(name = "RECOVERY_EMAIL", nullable = false)
    private Integer recoveryEmail = 1;

    @Column(name = "DAILY_REPORT_EMAIL", nullable = false)
    private Integer dailyReportEmail = 1;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getPreferenceId() {
        return preferenceId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Integer getFailureEmail() {
        return failureEmail;
    }

    public void setFailureEmail(Integer failureEmail) {
        this.failureEmail = failureEmail;
    }

    public Integer getRecoveryEmail() {
        return recoveryEmail;
    }

    public void setRecoveryEmail(Integer recoveryEmail) {
        this.recoveryEmail = recoveryEmail;
    }

    public Integer getDailyReportEmail() {
        return dailyReportEmail;
    }

    public void setDailyReportEmail(Integer dailyReportEmail) {
        this.dailyReportEmail = dailyReportEmail;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
