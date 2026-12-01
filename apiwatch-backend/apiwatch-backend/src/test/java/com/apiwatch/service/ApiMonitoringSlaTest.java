package com.apiwatch.service;

import com.apiwatch.entity.ApiCheckResult;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.repository.ApiCheckResultRepository;
import com.apiwatch.repository.MonitoredApiRepository;
import com.apiwatch.security.EncryptionService;
import com.apiwatch.security.UrlSecurityService;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ApiMonitoringSlaTest {

    @Test
    void calculatesCheckBasedUptimeForOwnedApiAndInclusiveDates() {
        ApiCheckResultRepository results = mock(ApiCheckResultRepository.class);
        MonitoredApiRepository apis = mock(MonitoredApiRepository.class);
        MonitoredApi api = new MonitoredApi();
        when(apis.findByApiIdAndUser_Email(9L, "owner@example.com"))
                .thenReturn(Optional.of(api));
        when(results
                .findAllByMonitoredApi_ApiIdAndMonitoredApi_User_EmailAndCheckedAtGreaterThanEqualAndCheckedAtLessThan(
                        eq(9L),
                        eq("owner@example.com"),
                        any(LocalDateTime.class),
                        any(LocalDateTime.class)
                )).thenReturn(List.of(result(1), result(1), result(0)));
        ApiMonitoringService service = new ApiMonitoringService(
                results,
                apis,
                mock(EmailAlertService.class),
                mock(ObjectMapper.class),
                mock(UrlSecurityService.class),
                mock(EncryptionService.class)
        );

        var report = service.getSlaReport(
                9L,
                " Owner@Example.com ",
                LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 11, 30),
                99.9
        );

        assertEquals(3, report.getTotalChecks());
        assertEquals(2, report.getSuccessfulChecks());
        assertEquals(1, report.getFailedChecks());
        assertEquals(66.67, report.getUptimePercentage());
        assertFalse(report.isSlaMet());
        verify(results)
                .findAllByMonitoredApi_ApiIdAndMonitoredApi_User_EmailAndCheckedAtGreaterThanEqualAndCheckedAtLessThan(
                        eq(9L),
                        eq("owner@example.com"),
                        eq(LocalDate.of(2026, 11, 1).atStartOfDay()),
                        eq(LocalDate.of(2026, 12, 1).atStartOfDay())
                );
    }

    @Test
    void rejectsInvalidSlaTargets() {
        ApiMonitoringService service = new ApiMonitoringService(
                mock(ApiCheckResultRepository.class),
                mock(MonitoredApiRepository.class),
                mock(EmailAlertService.class),
                mock(ObjectMapper.class),
                mock(UrlSecurityService.class),
                mock(EncryptionService.class)
        );

        assertThrows(ResponseStatusException.class, () -> service.getSlaReport(
                9L,
                "owner@example.com",
                LocalDate.now(),
                LocalDate.now(),
                Double.NaN
        ));
    }

    private ApiCheckResult result(int success) {
        ApiCheckResult result = new ApiCheckResult();
        result.setIsSuccess(success);
        return result;
    }
}
