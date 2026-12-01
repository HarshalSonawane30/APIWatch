package com.apiwatch.service;

import com.apiwatch.entity.ApiCheckResult;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.repository.ApiCheckResultRepository;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MonitoringReportServiceTest {

    @Test
    void reportUsesOwnerScopeAndEscapesFormulaInjection() {
        ApiCheckResultRepository repository = mock(ApiCheckResultRepository.class);
        MonitoredApi api = new MonitoredApi();
        api.setApiId(5L);
        ApiCheckResult result = new ApiCheckResult();
        result.setResultId(10L);
        result.setMonitoredApi(api);
        result.setHttpStatus(500);
        result.setResponseTimeMs(120L);
        result.setIsSuccess(0);
        result.setErrorMessage("=HYPERLINK(\"https://bad\")");

        when(repository
                .findTop10001ByMonitoredApi_User_EmailAndCheckedAtBetweenOrderByCheckedAtAsc(
                        eq("owner@example.com"), any(), any()
                )).thenReturn(List.of(result));

        String csv = new MonitoringReportService(repository)
                .generateCsv(" Owner@Example.com ");

        assertTrue(csv.startsWith("Result ID,API ID,HTTP Status,Response Time,Success,"));
        assertTrue(csv.contains("\"'=HYPERLINK("));
        verify(repository)
                .findTop10001ByMonitoredApi_User_EmailAndCheckedAtBetweenOrderByCheckedAtAsc(
                        eq("owner@example.com"), any(), any()
                );
    }

    @Test
    void reportRejectsMoreThanTenThousandRows() {
        ApiCheckResultRepository repository = mock(ApiCheckResultRepository.class);
        when(repository
                .findTop10001ByMonitoredApi_User_EmailAndCheckedAtBetweenOrderByCheckedAtAsc(
                        any(), any(), any()
                )).thenReturn(Collections.nCopies(10_001, new ApiCheckResult()));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> new MonitoringReportService(repository)
                        .generateCsv("owner@example.com")
        );

        assertEquals(413, exception.getStatusCode().value());
    }
}
