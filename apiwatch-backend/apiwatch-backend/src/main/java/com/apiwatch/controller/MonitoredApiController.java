
package com.apiwatch.controller;

import com.apiwatch.dto.CreateMonitoredApiRequest;
import com.apiwatch.dto.MonitoredApiResponse;
import com.apiwatch.dto.ApiConfigVersionResponse;
import com.apiwatch.service.ApiConfigVersionService;
import com.apiwatch.service.MonitoredApiService;

import org.springframework.data.domain.Page;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/monitored-apis")
public class MonitoredApiController {

    private final MonitoredApiService monitoredApiService;
    private final ApiConfigVersionService apiConfigVersionService;

    public MonitoredApiController(
            MonitoredApiService monitoredApiService,
            ApiConfigVersionService apiConfigVersionService
    ) {
        this.monitoredApiService = monitoredApiService;
        this.apiConfigVersionService = apiConfigVersionService;
    }

    // 1. Register a new monitored API
    @PostMapping
    public ResponseEntity<MonitoredApiResponse> createApi(
            @Valid @RequestBody CreateMonitoredApiRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        MonitoredApiResponse response =
                monitoredApiService.createApi(
                        userDetails.getUsername(),
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // 2. Get all APIs belonging to the logged-in user
    @GetMapping
    public ResponseEntity<List<MonitoredApiResponse>> getMyApis(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        List<MonitoredApiResponse> apis =
                monitoredApiService.getMyApis(
                        userDetails.getUsername()
                );

        return ResponseEntity.ok(apis);
    }

    @GetMapping("/search")
    public ResponseEntity<List<MonitoredApiResponse>> searchMyApis(
            @RequestParam String keyword,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        List<MonitoredApiResponse> results =
                monitoredApiService.searchMyApis(
                        userDetails.getUsername(),
                        keyword
                );

        return ResponseEntity.ok(results);
    }

    @GetMapping("/list")
    public ResponseEntity<Page<MonitoredApiResponse>> getSortedApis(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction,
            @RequestParam(required = false) Integer active,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        Page<MonitoredApiResponse> apis =
                monitoredApiService.getMyApisSorted(
                        userDetails.getUsername(),
                        page,
                        size,
                        sortBy,
                        direction,
                        active
                );

        return ResponseEntity.ok(apis);
    }

    // 3. Get a monitored API by ID
    @GetMapping("/{id}")
    public ResponseEntity<MonitoredApiResponse> getApiById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        MonitoredApiResponse response =
                monitoredApiService.getApiById(
                        id,
                        userDetails.getUsername()
                );

        return ResponseEntity.ok(response);
    }

    // 4. Update monitored API configuration
    @PutMapping("/{id}")
    public ResponseEntity<MonitoredApiResponse> updateApi(
            @PathVariable Long id,
            @Valid @RequestBody CreateMonitoredApiRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        MonitoredApiResponse response =
                monitoredApiService.updateApi(
                        id,
                        userDetails.getUsername(),
                        request
                );

        return ResponseEntity.ok(response);
    }

    // 5. Activate or deactivate API monitoring
    @PatchMapping("/{id}/status")
    public ResponseEntity<MonitoredApiResponse> updateApiStatus(
            @PathVariable Long id,
            @RequestParam boolean active,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        MonitoredApiResponse response =
                monitoredApiService.setApiActive(
                        userDetails.getUsername(),
                        id,
                        active
                );

        return ResponseEntity.ok(response);
    }

    // 6. Delete a monitored API
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteApi(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        monitoredApiService.deleteApi(
                userDetails.getUsername(),
                id
        );

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/versions")
    public ResponseEntity<List<ApiConfigVersionResponse>> getVersions(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(apiConfigVersionService.getVersions(
                id,
                userDetails.getUsername()
        ));
    }
}
