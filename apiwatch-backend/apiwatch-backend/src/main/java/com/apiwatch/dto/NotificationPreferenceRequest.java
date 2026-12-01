package com.apiwatch.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class NotificationPreferenceRequest {

    @NotNull
    @Min(0)
    @Max(1)
    private Integer failureEmail;

    @NotNull
    @Min(0)
    @Max(1)
    private Integer recoveryEmail;

    @NotNull
    @Min(0)
    @Max(1)
    private Integer dailyReportEmail;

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
}
