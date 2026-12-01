package com.apiwatch.service;

import com.apiwatch.entity.ApiIncident;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.repository.ApiIncidentRepository;
import com.apiwatch.repository.MonitoredApiRepository;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ApiIncidentServiceTest {

    @Test
    void filteredIncidentsNormalizeFiltersAndKeepOwnerScope() {
        ApiIncidentRepository repository = mock(ApiIncidentRepository.class);
        MonitoredApi api = new MonitoredApi();
        api.setApiId(12L);
        api.setApiName("Payments");
        ApiIncident incident = new ApiIncident();
        incident.setMonitoredApi(api);
        incident.setStatus("OPEN");
        incident.setSeverity("CRITICAL");
        when(repository
                .findAllByMonitoredApi_User_EmailAndStatusAndSeverityOrderByStartedAtDesc(
                        eq("owner@example.com"),
                        eq("OPEN"),
                        eq("CRITICAL"),
                        any(Pageable.class)
                )).thenReturn(new PageImpl<>(java.util.List.of(incident)));

        var result = new ApiIncidentService(
                repository,
                mock(MonitoredApiRepository.class)
        ).getFilteredIncidents(
                " Owner@Example.com ",
                "open",
                "critical",
                0,
                10
        );

        assertEquals(1, result.getTotalElements());
        assertEquals("Payments", result.getContent().getFirst().getApiName());
        verify(repository)
                .findAllByMonitoredApi_User_EmailAndStatusAndSeverityOrderByStartedAtDesc(
                        eq("owner@example.com"),
                        eq("OPEN"),
                        eq("CRITICAL"),
                        any(Pageable.class)
                );
    }

    @Test
    void openIncidentClassifiesConsecutiveFailuresAsHighPriority() {
        ApiIncidentRepository repository = mock(ApiIncidentRepository.class);
        MonitoredApiRepository apiRepository = mock(MonitoredApiRepository.class);
        MonitoredApi api = new MonitoredApi();
        api.setApiId(12L);
        api.setApiName("Payments");
        when(apiRepository.findByApiIdForUpdate(12L))
                .thenReturn(Optional.of(api));
        when(repository.findFirstByMonitoredApi_ApiIdAndStatusOrderByStartedAtDesc(
                12L, "OPEN"
        )).thenReturn(Optional.empty());

        new ApiIncidentService(repository, apiRepository).openIncident(
                api,
                "API failed 3 consecutive checks"
        );

        verify(repository).save(argThat(incident ->
                "HIGH".equals(incident.getSeverity())
                        && Integer.valueOf(2).equals(incident.getPriority())
        ));
    }

    @Test
    void acknowledgeIncidentUpdatesOnlyAnOpenIncidentOwnedByCaller() {
        ApiIncidentRepository repository = mock(ApiIncidentRepository.class);
        ApiIncident incident = new ApiIncident();
        incident.setStatus("OPEN");
        when(repository.findByIncidentIdAndMonitoredApi_User_Email(
                7L, "owner@example.com"
        )).thenReturn(Optional.of(incident));

        new ApiIncidentService(repository, mock(MonitoredApiRepository.class))
                .acknowledgeIncident(7L, " Owner@Example.com ");

        assertEquals("owner@example.com", incident.getAcknowledgedBy());
        assertTrue(incident.getAcknowledgedAt() != null);
    }

    @Test
    void acknowledgeIncidentHidesIncidentsOwnedBySomeoneElse() {
        ApiIncidentRepository repository = mock(ApiIncidentRepository.class);
        when(repository.findByIncidentIdAndMonitoredApi_User_Email(
                eq(7L), any(String.class)
        )).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> new ApiIncidentService(
                        repository,
                        mock(MonitoredApiRepository.class)
                ).acknowledgeIncident(7L, "other@example.com")
        );

        assertEquals(404, exception.getStatusCode().value());
        verify(repository, never()).save(any());
    }

    @Test
    void resolveIncidentReturnsTrueOnlyWhenOpenIncidentExists() {
        ApiIncidentRepository repository = mock(ApiIncidentRepository.class);
        MonitoredApiRepository apiRepository = mock(MonitoredApiRepository.class);
        ApiIncident incident = new ApiIncident();
        MonitoredApi api = new MonitoredApi();
        api.setApiId(12L);
        when(apiRepository.findByApiIdForUpdate(12L))
                .thenReturn(Optional.of(api));

        when(repository.findFirstByMonitoredApi_ApiIdAndStatusOrderByStartedAtDesc(
                12L,
                "OPEN"
        )).thenReturn(Optional.of(incident));

        ApiIncidentService service = new ApiIncidentService(
                repository,
                apiRepository
        );

        assertTrue(service.resolveIncident(api));
        assertTrue("RESOLVED".equals(incident.getStatus()));
        assertTrue(incident.getResolvedAt() != null);
        verify(repository).save(incident);
    }

    @Test
    void resolveIncidentReturnsFalseWhenNoOpenIncidentExists() {
        ApiIncidentRepository repository = mock(ApiIncidentRepository.class);
        MonitoredApiRepository apiRepository = mock(MonitoredApiRepository.class);
        MonitoredApi api = new MonitoredApi();
        api.setApiId(12L);
        when(apiRepository.findByApiIdForUpdate(12L))
                .thenReturn(Optional.of(api));

        when(repository.findFirstByMonitoredApi_ApiIdAndStatusOrderByStartedAtDesc(
                12L,
                "OPEN"
        )).thenReturn(Optional.empty());

        ApiIncidentService service = new ApiIncidentService(
                repository,
                apiRepository
        );

        assertFalse(service.resolveIncident(api));
    }
}
