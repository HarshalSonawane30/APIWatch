package com.apiwatch.service;

import com.apiwatch.repository.ApiCheckResultRepository;
import com.apiwatch.repository.MonitoredApiRepository;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ScheduledReportServiceTest {

    @Test
    void onlyTheInstanceThatClaimsTheUserDaySendsAReport() {
        ApiCheckResultRepository results = mock(ApiCheckResultRepository.class);
        MonitoredApiRepository apis = mock(MonitoredApiRepository.class);
        DailyReportDeliveryService deliveries =
                mock(DailyReportDeliveryService.class);
        EmailAlertService email = mock(EmailAlertService.class);
        when(apis.findDistinctOwnerEmails()).thenReturn(List.of(
                "Owner@example.com",
                "owner@example.com"
        ));
        when(email.isDailyReportEnabled("owner@example.com")).thenReturn(true);
        when(results
                .countByMonitoredApi_User_EmailAndIsSuccessAndCheckedAtAfter(
                        any(), eq(1), any()
                )).thenReturn(8L);
        when(results
                .countByMonitoredApi_User_EmailAndIsSuccessAndCheckedAtAfter(
                        any(), eq(0), any()
                )).thenReturn(2L);
        doThrow(new DataIntegrityViolationException("already claimed"))
                .when(deliveries).claim(eq("owner@example.com"), any());

        new ScheduledReportService(results, apis, deliveries, email)
                .sendDailyReport();

        verify(deliveries).claim(eq("owner@example.com"), any());
        verify(email, never()).sendDailyReport(any(), anyLong(), anyLong());
    }

    @Test
    void disabledDailyPreferenceSkipsClaimAndEmail() {
        ApiCheckResultRepository results = mock(ApiCheckResultRepository.class);
        MonitoredApiRepository apis = mock(MonitoredApiRepository.class);
        DailyReportDeliveryService deliveries =
                mock(DailyReportDeliveryService.class);
        EmailAlertService email = mock(EmailAlertService.class);
        NotificationPreferenceService preferences =
                mock(NotificationPreferenceService.class);
        when(apis.findDistinctOwnerEmails())
                .thenReturn(List.of("owner@example.com"));
        when(preferences.isDailyReportEmailEnabled("owner@example.com"))
                .thenReturn(false);

        new ScheduledReportService(results, apis, deliveries, email, preferences)
                .sendDailyReport();

        verify(deliveries, never()).claim(any(), any());
        verify(email, never()).sendDailyReport(any(), anyLong(), anyLong());
    }
}
