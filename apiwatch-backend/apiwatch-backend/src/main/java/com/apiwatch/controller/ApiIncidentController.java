package com.apiwatch.controller;

import com.apiwatch.dto.ApiIncidentResponse;
import com.apiwatch.service.ApiIncidentService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.data.domain.Page;

import java.util.List;

@RestController
@RequestMapping("/api/incidents")
public class ApiIncidentController {

    private final ApiIncidentService incidentService;

    public ApiIncidentController(ApiIncidentService incidentService) {
        this.incidentService = incidentService;
    }

    @GetMapping
    public List<ApiIncidentResponse> getMyIncidents(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return incidentService.getMyIncidents(userDetails.getUsername());
    }

    @GetMapping("/filter")
    public ResponseEntity<Page<ApiIncidentResponse>> getFilteredIncidents(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String severity,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(incidentService.getFilteredIncidents(
                userDetails.getUsername(),
                status,
                severity,
                page,
                size
        ));
    }

    @PatchMapping("/{incidentId}/acknowledge")
    public ResponseEntity<String> acknowledgeIncident(
            @PathVariable Long incidentId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        incidentService.acknowledgeIncident(
                incidentId,
                userDetails.getUsername()
        );
        return ResponseEntity.ok("Incident acknowledged successfully");
    }
}
