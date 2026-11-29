
package com.apiwatch.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CreateMonitoredApiRequest {

    @NotBlank(message = "API name is required")
    @Size(max = 150, message = "API name cannot exceed 150 characters")
    private String apiName;

    @NotBlank(message = "API URL is required")
    @Size(max = 2000, message = "API URL cannot exceed 2000 characters")
    @Pattern(
            regexp = "^https?://.+",
            message = "API URL must start with http:// or https://"
    )
    private String apiUrl;

    @NotBlank(message = "HTTP method is required")
    @Pattern(
            regexp = "GET|POST|PUT|PATCH|DELETE|HEAD|OPTIONS",
            message = "Invalid HTTP method"
    )
    private String httpMethod = "GET";

    @NotNull(message = "Expected status is required")
    @Min(value = 100, message = "Status must be at least 100")
    @Max(value = 599, message = "Status cannot exceed 599")
    private Integer expectedStatus = 200;

    @NotNull(message = "Monitoring interval is required")
    @Min(value = 10, message = "Minimum interval is 10 seconds")
    @Max(value = 86400, message = "Maximum interval is 86400 seconds")
    private Integer intervalSeconds = 60;

    public CreateMonitoredApiRequest() {
    }

    public String getApiName() {
        return apiName;
    }

    public void setApiName(String apiName) {
        this.apiName = apiName;
    }

    public String getApiUrl() {
        return apiUrl;
    }

    public void setApiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    public String getHttpMethod() {
        return httpMethod;
    }

    public void setHttpMethod(String httpMethod) {
        this.httpMethod = httpMethod;
    }

    public Integer getExpectedStatus() {
        return expectedStatus;
    }

    public void setExpectedStatus(Integer expectedStatus) {
        this.expectedStatus = expectedStatus;
    }

    public Integer getIntervalSeconds() {
        return intervalSeconds;
    }

    public void setIntervalSeconds(Integer intervalSeconds) {
        this.intervalSeconds = intervalSeconds;
    }
}
