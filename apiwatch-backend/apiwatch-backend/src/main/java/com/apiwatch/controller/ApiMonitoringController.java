
package com.apiwatch.controller;

import com.apiwatch.dto.ApiCheckResultResponse;
import com.apiwatch.dto.ApiCheckHistoryResponse;
import com.apiwatch.dto.ApiStatisticsResponse;
import com.apiwatch.dto.DashboardStatisticsResponse;
import com.apiwatch.dto.ApiHealthResponse;
import com.apiwatch.dto.ApiResponseTimeStatistics;
import com.apiwatch.dto.ApiResponseTimeTrendResponse;
import com.apiwatch.dto.MonitoringAnalyticsResponse;
import com.apiwatch.dto.DailyMonitoringAnalyticsResponse;
import com.apiwatch.dto.SlaReportResponse;
import com.apiwatch.service.ApiMonitoringService;
import com.apiwatch.service.MonitoringRateLimitService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/monitoring")
@SecurityRequirement(name = "Bearer Authentication")
public class ApiMonitoringController {

    private final ApiMonitoringService monitoringService;
    private final MonitoringRateLimitService rateLimitService;

    public ApiMonitoringController(
            ApiMonitoringService monitoringService,
            MonitoringRateLimitService rateLimitService
    ) {
        this.monitoringService = monitoringService;
        this.rateLimitService = rateLimitService;
    }

    @PostMapping("/{apiId}/check")
    public ResponseEntity<ApiCheckResultResponse> checkApi(
            @PathVariable Long apiId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String email = userDetails.getUsername();
        if (!rateLimitService.isAllowed(email)) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Rate limit exceeded. Try again after one minute."
            );
        }

        var result = monitoringService.checkApi(apiId, email);

        return ResponseEntity.ok(ApiCheckResultResponse.from(result));
    }

    @GetMapping("/{apiId}/history")
    public ResponseEntity<List<ApiCheckHistoryResponse>> getApiHistory(
            @PathVariable Long apiId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(monitoringService.getApiHistory(
                apiId,
                userDetails.getUsername()
        ));
    }

    @GetMapping("/{apiId}/history/paginated")
    public ResponseEntity<Page<ApiCheckHistoryResponse>> getPaginatedApiHistory(
            @PathVariable Long apiId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        Page<ApiCheckHistoryResponse> history =
                monitoringService.getPaginatedApiHistory(
                        apiId,
                        userDetails.getUsername(),
                        page,
                        size
                );

        return ResponseEntity.ok(history);
    }

    @GetMapping("/{apiId}/history/filter")
    public ResponseEntity<Page<ApiCheckHistoryResponse>> getFilteredApiHistory(
            @PathVariable Long apiId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        Page<ApiCheckHistoryResponse> history =
                monitoringService.getFilteredApiHistory(
                        apiId,
                        userDetails.getUsername(),
                        startDate,
                        endDate,
                        page,
                        size
                );

        return ResponseEntity.ok(history);
    }

    @GetMapping("/{apiId}/history/status")
    public ResponseEntity<Page<ApiCheckHistoryResponse>> getHistoryByStatus(
            @PathVariable Long apiId,
            @RequestParam(defaultValue = "ALL") String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        Page<ApiCheckHistoryResponse> history =
                monitoringService.getHistoryByStatus(
                        apiId,
                        userDetails.getUsername(),
                        status,
                        page,
                        size
                );

        return ResponseEntity.ok(history);
    }

    @GetMapping("/{apiId}/statistics")
    public ResponseEntity<ApiStatisticsResponse> getApiStatistics(
            @PathVariable Long apiId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        ApiStatisticsResponse statistics = monitoringService.getApiStatistics(
                apiId,
                userDetails.getUsername()
        );

        return ResponseEntity.ok(statistics);
    }

    @GetMapping("/{apiId}/sla-report")
    public ResponseEntity<SlaReportResponse> getSlaReport(
            @PathVariable Long apiId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,
            @RequestParam(defaultValue = "99.9") double targetSla,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(monitoringService.getSlaReport(
                apiId,
                userDetails.getUsername(),
                startDate,
                endDate,
                targetSla
        ));
    }

    @GetMapping("/{apiId}/response-time")
    public ResponseEntity<ApiResponseTimeStatistics> getResponseTimeStatistics(
            @PathVariable Long apiId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        ApiResponseTimeStatistics statistics =
                monitoringService.getResponseTimeStatistics(
                        apiId,
                        userDetails.getUsername()
                );

        return ResponseEntity.ok(statistics);
    }

    @GetMapping("/{apiId}/response-time/trend")
    public ResponseEntity<List<ApiResponseTimeTrendResponse>> getResponseTimeTrend(
            @PathVariable Long apiId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        List<ApiResponseTimeTrendResponse> trend =
                monitoringService.getResponseTimeTrend(
                        apiId,
                        userDetails.getUsername()
                );

        return ResponseEntity.ok(trend);
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardStatisticsResponse> getDashboard(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        DashboardStatisticsResponse dashboard =
                monitoringService.getDashboardStatistics(
                        userDetails.getUsername()
                );

        return ResponseEntity.ok(dashboard);
    }

    @GetMapping("/health")
    public ResponseEntity<List<ApiHealthResponse>> getAllApiHealth(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        List<ApiHealthResponse> healthList =
                monitoringService.getAllApiHealth(
                        userDetails.getUsername()
                );

        return ResponseEntity.ok(healthList);
    }

    @GetMapping("/analytics")
    public ResponseEntity<MonitoringAnalyticsResponse> getAnalytics(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(
                monitoringService.getAnalytics(userDetails.getUsername())
        );
    }

    @GetMapping("/analytics/daily")
    public ResponseEntity<List<DailyMonitoringAnalyticsResponse>> getDailyAnalytics(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(
                monitoringService.getDailyAnalytics(userDetails.getUsername())
        );
    }
}
