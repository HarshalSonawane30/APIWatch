package com.apiwatch.dto;

import java.time.LocalDateTime;

public class ApiResponseTimeTrendResponse {

    private LocalDateTime checkedAt;
    private Long responseTimeMs;
    private Integer httpStatus;
    private Integer isSuccess;

    public ApiResponseTimeTrendResponse(
            LocalDateTime checkedAt,
            Long responseTimeMs,
            Integer httpStatus,
            Integer isSuccess
    ) {
        this.checkedAt = checkedAt;
        this.responseTimeMs = responseTimeMs;
        this.httpStatus = httpStatus;
        this.isSuccess = isSuccess;
    }

    public LocalDateTime getCheckedAt() {
        return checkedAt;
    }

    public Long getResponseTimeMs() {
        return responseTimeMs;
    }

    public Integer getHttpStatus() {
        return httpStatus;
    }

    public Integer getIsSuccess() {
        return isSuccess;
    }
}
