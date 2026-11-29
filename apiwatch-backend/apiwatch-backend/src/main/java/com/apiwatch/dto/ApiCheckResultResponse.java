package com.apiwatch.dto;

import com.apiwatch.entity.ApiCheckResult;

import java.time.LocalDateTime;

/** Safe API representation of a monitoring result. */
public record ApiCheckResultResponse(
        Long resultId,
        Long apiId,
        Integer httpStatus,
        Long responseTimeMs,
        Integer isSuccess,
        String errorMessage,
        LocalDateTime checkedAt
) {
    public static ApiCheckResultResponse from(ApiCheckResult result) {
        return new ApiCheckResultResponse(
                result.getResultId(),
                result.getMonitoredApi().getApiId(),
                result.getHttpStatus(),
                result.getResponseTimeMs(),
                result.getIsSuccess(),
                result.getErrorMessage(),
                result.getCheckedAt()
        );
    }
}
