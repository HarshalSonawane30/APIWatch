
package com.apiwatch.controller;

import com.apiwatch.dto.ApiCheckResultResponse;
import com.apiwatch.dto.ApiCheckHistoryResponse;
import com.apiwatch.dto.ApiStatisticsResponse;
import com.apiwatch.dto.DashboardStatisticsResponse;
import com.apiwatch.dto.ApiHealthResponse;
import com.apiwatch.service.ApiMonitoringService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/monitoring")
public class ApiMonitoringController {

    private final ApiMonitoringService monitoringService;

    public ApiMonitoringController(
            ApiMonitoringService monitoringService
    ) {
        this.monitoringService = monitoringService;
    }

    @PostMapping("/{apiId}/check")
    public ResponseEntity<ApiCheckResultResponse> checkApi(
            @PathVariable Long apiId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        var result = monitoringService.checkApi(
                apiId,
                userDetails.getUsername()
        );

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
}
