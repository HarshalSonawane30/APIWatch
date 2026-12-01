package com.apiwatch.service;

import com.apiwatch.dto.ApiIncidentResponse;
import com.apiwatch.entity.ApiIncident;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.repository.ApiIncidentRepository;
import com.apiwatch.repository.MonitoredApiRepository;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ApiIncidentService {

    private final ApiIncidentRepository incidentRepository;
    private final MonitoredApiRepository apiRepository;

    public ApiIncidentService(
            ApiIncidentRepository incidentRepository,
            MonitoredApiRepository apiRepository
    ) {
        this.incidentRepository = incidentRepository;
        this.apiRepository = apiRepository;
    }

    @Transactional
    public void openIncident(MonitoredApi api, String description) {
        lockApi(api);
        boolean alreadyOpen = incidentRepository
                .findFirstByMonitoredApi_ApiIdAndStatusOrderByStartedAtDesc(
                        api.getApiId(),
                        "OPEN"
                )
                .isPresent();

        if (alreadyOpen) {
            return;
        }

        ApiIncident incident = new ApiIncident();
        incident.setMonitoredApi(api);
        incident.setIncidentTitle("API failure: " + api.getApiName());
        incident.setDescription(description);
        incident.setStatus("OPEN");
        String normalizedDescription = description == null
                ? ""
                : description.toLowerCase(java.util.Locale.ROOT);
        if (normalizedDescription.contains("unavailable")) {
            incident.setSeverity("CRITICAL");
            incident.setPriority(1);
        } else if (normalizedDescription.contains("consecutive")) {
            incident.setSeverity("HIGH");
            incident.setPriority(2);
        } else {
            incident.setSeverity("MEDIUM");
            incident.setPriority(3);
        }
        incidentRepository.save(incident);
    }

    @Transactional
    public void acknowledgeIncident(Long incidentId, String email) {
        String normalizedEmail = email.trim().toLowerCase(java.util.Locale.ROOT);
        ApiIncident incident = incidentRepository
                .findByIncidentIdAndMonitoredApi_User_Email(
                        incidentId,
                        normalizedEmail
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Incident not found"
                ));

        if (!"OPEN".equals(incident.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only open incidents can be acknowledged"
            );
        }
        if (incident.getAcknowledgedAt() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Incident is already acknowledged"
            );
        }

        incident.setAcknowledgedBy(normalizedEmail);
        incident.setAcknowledgedAt(LocalDateTime.now());
    }

    @Transactional
    public boolean resolveIncident(MonitoredApi api) {
        lockApi(api);
        return incidentRepository
                .findFirstByMonitoredApi_ApiIdAndStatusOrderByStartedAtDesc(
                        api.getApiId(),
                        "OPEN"
                )
                .map(incident -> {
                    incident.setStatus("RESOLVED");
                    incident.setResolvedAt(LocalDateTime.now());
                    incidentRepository.save(incident);
                    return true;
                })
                .orElse(false);
    }

    private void lockApi(MonitoredApi api) {
        apiRepository.findByApiIdForUpdate(api.getApiId())
                .orElseThrow(() -> new IllegalStateException(
                        "Monitored API no longer exists"
                ));
    }

    @Transactional(readOnly = true)
    public List<ApiIncidentResponse> getMyIncidents(String email) {
        return incidentRepository
                .findAllByMonitoredApi_User_EmailOrderByStartedAtDesc(
                        email.trim().toLowerCase()
                )
                .stream()
                .map(incident -> new ApiIncidentResponse(
                        incident.getIncidentId(),
                        incident.getMonitoredApi().getApiId(),
                        incident.getMonitoredApi().getApiName(),
                        incident.getIncidentTitle(),
                        incident.getDescription(),
                        incident.getStatus(),
                        incident.getStartedAt(),
                        incident.getResolvedAt(),
                        incident.getSeverity(),
                        incident.getPriority(),
                        incident.getAcknowledgedBy(),
                        incident.getAcknowledgedAt()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<ApiIncidentResponse> getFilteredIncidents(
            String email,
            String status,
            String severity,
            int page,
            int size
    ) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be >= 0 and size must be between 1 and 100"
            );
        }

        String normalizedStatus = normalizeFilter(status);
        String normalizedSeverity = normalizeFilter(severity);
        if (normalizedStatus != null
                && !List.of("OPEN", "RESOLVED").contains(normalizedStatus)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status must be OPEN or RESOLVED"
            );
        }
        if (normalizedSeverity != null
                && !List.of("CRITICAL", "HIGH", "MEDIUM", "LOW")
                .contains(normalizedSeverity)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Severity must be CRITICAL, HIGH, MEDIUM, or LOW"
            );
        }

        String normalizedEmail = email.trim().toLowerCase(java.util.Locale.ROOT);
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "startedAt")
        );
        Page<ApiIncident> incidents;
        if (normalizedStatus != null && normalizedSeverity != null) {
            incidents = incidentRepository
                    .findAllByMonitoredApi_User_EmailAndStatusAndSeverityOrderByStartedAtDesc(
                            normalizedEmail,
                            normalizedStatus,
                            normalizedSeverity,
                            pageable
                    );
        } else if (normalizedStatus != null) {
            incidents = incidentRepository
                    .findAllByMonitoredApi_User_EmailAndStatusOrderByStartedAtDesc(
                            normalizedEmail,
                            normalizedStatus,
                            pageable
                    );
        } else if (normalizedSeverity != null) {
            incidents = incidentRepository
                    .findAllByMonitoredApi_User_EmailAndSeverityOrderByStartedAtDesc(
                            normalizedEmail,
                            normalizedSeverity,
                            pageable
                    );
        } else {
            incidents = incidentRepository
                    .findAllByMonitoredApi_User_EmailOrderByStartedAtDesc(
                            normalizedEmail,
                            pageable
                    );
        }

        return incidents.map(this::toResponse);
    }

    private String normalizeFilter(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim().toUpperCase(java.util.Locale.ROOT);
    }

    private ApiIncidentResponse toResponse(ApiIncident incident) {
        return new ApiIncidentResponse(
                incident.getIncidentId(),
                incident.getMonitoredApi().getApiId(),
                incident.getMonitoredApi().getApiName(),
                incident.getIncidentTitle(),
                incident.getDescription(),
                incident.getStatus(),
                incident.getStartedAt(),
                incident.getResolvedAt(),
                incident.getSeverity(),
                incident.getPriority(),
                incident.getAcknowledgedBy(),
                incident.getAcknowledgedAt()
        );
    }
}
