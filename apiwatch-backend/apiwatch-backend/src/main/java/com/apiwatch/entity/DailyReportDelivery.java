package com.apiwatch.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;

@Entity
@Table(
        name = "API_DAILY_REPORT_SENDS",
        uniqueConstraints = @UniqueConstraint(
                name = "UK_DAILY_REPORT_USER_DATE",
                columnNames = {"USER_EMAIL", "REPORT_DATE"}
        )
)
public class DailyReportDelivery {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "daily_report_send_seq"
    )
    @SequenceGenerator(
            name = "daily_report_send_seq",
            sequenceName = "SEQ_API_DAILY_REPORT_SENDS",
            allocationSize = 1
    )
    @Column(name = "SEND_ID")
    private Long sendId;

    @Column(name = "USER_EMAIL", nullable = false, length = 150)
    private String userEmail;

    @Column(name = "REPORT_DATE", nullable = false)
    private LocalDate reportDate;

    public Long getSendId() {
        return sendId;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public LocalDate getReportDate() {
        return reportDate;
    }

    public void setReportDate(LocalDate reportDate) {
        this.reportDate = reportDate;
    }
}
