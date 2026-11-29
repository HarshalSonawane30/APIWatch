package com.apiwatch.service;

import com.apiwatch.dto.DailyMonitoringAnalyticsResponse;
import com.apiwatch.dto.DashboardStatisticsResponse;
import com.apiwatch.entity.ApiAuthType;
import com.apiwatch.entity.ApiCheckResult;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.repository.ApiCheckResultRepository;
import com.apiwatch.repository.MonitoredApiRepository;
import com.apiwatch.security.EncryptionService;
import com.apiwatch.security.UrlSecurityService;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpRequest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ApiMonitoringAnalyticsTest {

    @Test
    void dashboardIncludesAverageResponseTimeAndRecentFailures() {
        ApiCheckResultRepository resultRepository =
                mock(ApiCheckResultRepository.class);
        MonitoredApiRepository apiRepository = mock(MonitoredApiRepository.class);
        when(apiRepository.countByUser_Email("owner@example.com")).thenReturn(2L);
        when(apiRepository.countByUser_EmailAndIsActive("owner@example.com", 1))
                .thenReturn(1L);
        when(resultRepository.countByMonitoredApi_User_EmailAndIsSuccess(
                "owner@example.com", 1
        )).thenReturn(8L);
        when(resultRepository.countByMonitoredApi_User_EmailAndIsSuccess(
                "owner@example.com", 0
        )).thenReturn(2L);
        when(resultRepository
                .countByMonitoredApi_User_EmailAndIsSuccessAndCheckedAtAfter(
                        org.mockito.ArgumentMatchers.eq("owner@example.com"),
                        org.mockito.ArgumentMatchers.eq(0),
                        any(LocalDateTime.class)
                )).thenReturn(1L);
        when(resultRepository.getAverageResponseTimeByUserEmail("owner@example.com"))
                .thenReturn(245.6);

        ApiMonitoringService service = new ApiMonitoringService(
                resultRepository,
                apiRepository,
                mock(EmailAlertService.class),
                mock(ObjectMapper.class),
                mock(UrlSecurityService.class),
                mock(EncryptionService.class)
        );

        DashboardStatisticsResponse dashboard =
                service.getDashboardStatistics(" Owner@Example.com ");

        assertEquals(2L, dashboard.getTotalApis());
        assertEquals(1L, dashboard.getActiveApis());
        assertEquals(1L, dashboard.getInactiveApis());
        assertEquals(10L, dashboard.getTotalChecks());
        assertEquals(80.0, dashboard.getUptimePercentage());
        assertEquals(245.6, dashboard.getAverageResponseTimeMs());
        assertEquals(1L, dashboard.getFailedChecksLast24Hours());
    }

    @Test
    void validatesConfiguredJsonPathValue() {
        ApiMonitoringService service = serviceWith(mock(EncryptionService.class));
        MonitoredApi api = new MonitoredApi();
        api.setExpectedJsonPath("$.status");
        api.setExpectedJsonValue("success");

        Boolean matches = ReflectionTestUtils.invokeMethod(
                service,
                "validateJsonResponse",
                "{\"status\":\"success\"}",
                api
        );
        Boolean mismatches = ReflectionTestUtils.invokeMethod(
                service,
                "validateJsonResponse",
                "{\"status\":\"failed\"}",
                api
        );

        assertEquals(Boolean.TRUE, matches);
        assertEquals(Boolean.FALSE, mismatches);
    }

    @Test
    void enforcesResponseTimeLimitAndPerApiAlertSetting() {
        ApiMonitoringService service = serviceWith(mock(EncryptionService.class));
        MonitoredApi api = new MonitoredApi();
        api.setMaxResponseTimeMs(3000L);
        api.setAlertEnabled(0);

        assertEquals(Boolean.TRUE, ReflectionTestUtils.invokeMethod(
                service, "isResponseTimeWithinLimit", 2999L, api
        ));
        assertEquals(Boolean.FALSE, ReflectionTestUtils.invokeMethod(
                service, "isResponseTimeWithinLimit", 3001L, api
        ));
        assertEquals(Boolean.FALSE, ReflectionTestUtils.invokeMethod(
                service, "shouldSendFailureAlert", 0, api
        ));

        api.setAlertEnabled(1);
        assertEquals(Boolean.TRUE, ReflectionTestUtils.invokeMethod(
                service, "shouldSendFailureAlert", 0, api
        ));
    }

    @Test
    void appliesBearerAuthenticationHeader() {
        EncryptionService encryptionService = mock(EncryptionService.class);
        when(encryptionService.decrypt("encrypted-token")).thenReturn("test-token");
        ApiMonitoringService service = serviceWith(encryptionService);
        MonitoredApi api = apiWithAuth(ApiAuthType.BEARER);
        api.setAuthSecret("encrypted-token");
        HttpRequest.Builder request = HttpRequest.newBuilder(
                URI.create("https://example.com/resource")
        );

        ReflectionTestUtils.invokeMethod(service, "applyAuthentication", request, api);

        assertEquals("Bearer test-token",
                request.build().headers().firstValue("Authorization").orElseThrow());
    }

    @Test
    void appliesBasicAuthenticationHeader() {
        EncryptionService encryptionService = mock(EncryptionService.class);
        when(encryptionService.decrypt("encrypted-password")).thenReturn("p@ss");
        ApiMonitoringService service = serviceWith(encryptionService);
        MonitoredApi api = apiWithAuth(ApiAuthType.BASIC);
        api.setAuthSecret("encrypted-password");
        api.setAuthUsername("api-user");
        HttpRequest.Builder request = HttpRequest.newBuilder(
                URI.create("https://example.com/resource")
        );

        ReflectionTestUtils.invokeMethod(service, "applyAuthentication", request, api);

        assertEquals("Basic YXBpLXVzZXI6cEBzcw==",
                request.build().headers().firstValue("Authorization").orElseThrow());
    }

    @Test
    void appliesConfiguredApiKeyHeader() {
        EncryptionService encryptionService = mock(EncryptionService.class);
        when(encryptionService.decrypt("encrypted-key")).thenReturn("test-key");
        ApiMonitoringService service = serviceWith(encryptionService);
        MonitoredApi api = apiWithAuth(ApiAuthType.API_KEY);
        api.setAuthSecret("encrypted-key");
        api.setAuthHeaderName("X-API-Key");
        HttpRequest.Builder request = HttpRequest.newBuilder(
                URI.create("https://example.com/resource")
        );

        ReflectionTestUtils.invokeMethod(service, "applyAuthentication", request, api);

        assertEquals("test-key",
                request.build().headers().firstValue("X-API-Key").orElseThrow());
    }

    @Test
    void groupsTheLastThirtyDaysByDateAndCalculatesMetrics() {
        ApiCheckResultRepository resultRepository =
                mock(ApiCheckResultRepository.class);
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.minusDays(29).atStartOfDay();
        when(resultRepository
                .findAllByMonitoredApi_User_EmailAndCheckedAtGreaterThanEqualOrderByCheckedAtAsc(
                        "owner@example.com", start
                )).thenReturn(List.of(
                result(today.atTime(8, 0), 1, 100L),
                result(today.atTime(9, 0), 1, 200L),
                result(today.atTime(10, 0), 0, null)
        ));

        ApiMonitoringService service = serviceWith(
                mock(EncryptionService.class), resultRepository
        );

        List<DailyMonitoringAnalyticsResponse> analytics =
                service.getDailyAnalytics(" Owner@Example.com ");

        assertEquals(1, analytics.size());
        DailyMonitoringAnalyticsResponse day = analytics.getFirst();
        assertEquals(today, day.getDate());
        assertEquals(3, day.getTotalChecks());
        assertEquals(2, day.getSuccessfulChecks());
        assertEquals(1, day.getFailedChecks());
        assertEquals(150.0, day.getAverageResponseTimeMs());
        verify(resultRepository)
                .findAllByMonitoredApi_User_EmailAndCheckedAtGreaterThanEqualOrderByCheckedAtAsc(
                        "owner@example.com", start
                );
    }

    private ApiCheckResult result(
            LocalDateTime checkedAt,
            int success,
            Long responseTime
    ) {
        ApiCheckResult result = new ApiCheckResult();
        result.setCheckedAt(checkedAt);
        result.setIsSuccess(success);
        result.setResponseTimeMs(responseTime);
        return result;
    }

    private ApiMonitoringService serviceWith(EncryptionService encryptionService) {
        return serviceWith(encryptionService, mock(ApiCheckResultRepository.class));
    }

    private ApiMonitoringService serviceWith(
            EncryptionService encryptionService,
            ApiCheckResultRepository resultRepository
    ) {
        return new ApiMonitoringService(
                resultRepository,
                mock(MonitoredApiRepository.class),
                mock(EmailAlertService.class),
                mock(ObjectMapper.class),
                mock(UrlSecurityService.class),
                encryptionService
        );
    }

    private MonitoredApi apiWithAuth(ApiAuthType authType) {
        MonitoredApi api = new MonitoredApi();
        api.setAuthType(authType);
        return api;
    }
}
