package com.apiwatch.dto;

import com.apiwatch.entity.ApiCheckResult;

import java.time.LocalDateTime;

public class ApiCheckHistoryResponse {

    private Long resultId;
    private Long apiId;
    private Integer httpStatus;
    private Long responseTimeMs;
    private Integer isSuccess;
    private String errorMessage;
    private LocalDateTime checkedAt;
    private String responseBody;

    public ApiCheckHistoryResponse(
            Long resultId,
            Long apiId,
            Integer httpStatus,
            Long responseTimeMs,
            Integer isSuccess,
            String errorMessage,
            LocalDateTime checkedAt,
            String responseBody
    ) {
        this.resultId = resultId;
        this.apiId = apiId;
        this.httpStatus = httpStatus;
        this.responseTimeMs = responseTimeMs;
        this.isSuccess = isSuccess;
        this.errorMessage = errorMessage;
        this.checkedAt = checkedAt;
        this.responseBody = responseBody;
    }

    public static ApiCheckHistoryResponse from(ApiCheckResult result) {
        return new ApiCheckHistoryResponse(
                result.getResultId(),
                result.getMonitoredApi().getApiId(),
                result.getHttpStatus(),
                result.getResponseTimeMs(),
                result.getIsSuccess(),
                result.getErrorMessage(),
                result.getCheckedAt(),
                result.getResponseBody()
        );
    }

    public Long getResultId() { return resultId; }
    public Long getApiId() { return apiId; }
    public Integer getHttpStatus() { return httpStatus; }
    public Long getResponseTimeMs() { return responseTimeMs; }
    public Integer getIsSuccess() { return isSuccess; }
    public String getErrorMessage() { return errorMessage; }
    public LocalDateTime getCheckedAt() { return checkedAt; }
    public String getResponseBody() { return responseBody; }
}
