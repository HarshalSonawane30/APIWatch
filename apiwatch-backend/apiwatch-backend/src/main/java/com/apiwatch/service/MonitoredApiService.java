
package com.apiwatch.service;

import com.apiwatch.dto.CreateMonitoredApiRequest;
import com.apiwatch.dto.MonitoredApiResponse;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.entity.User;
import com.apiwatch.entity.ApiAuthType;
import com.apiwatch.repository.MonitoredApiRepository;
import com.apiwatch.repository.UserRepository;
import com.apiwatch.security.EncryptionService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class MonitoredApiService {

    private final MonitoredApiRepository monitoredApiRepository;
    private final UserRepository userRepository;
    private final EncryptionService encryptionService;
    private final ApiAuditService auditService;
    private final ApiConfigVersionService apiConfigVersionService;

    public MonitoredApiService(
            MonitoredApiRepository monitoredApiRepository,
            UserRepository userRepository,
            EncryptionService encryptionService,
            ApiAuditService auditService,
            ApiConfigVersionService apiConfigVersionService
    ) {
        this.monitoredApiRepository = monitoredApiRepository;
        this.userRepository = userRepository;
        this.encryptionService = encryptionService;
        this.auditService = auditService;
        this.apiConfigVersionService = apiConfigVersionService;
    }

    // 1. Register a new API
    public MonitoredApiResponse createApi(
            String email,
            CreateMonitoredApiRequest request
    ) {
        User user = userRepository.findByEmail(
                normalizeEmail(email)
        ).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                )
        );

        MonitoredApi api = new MonitoredApi();

        api.setUser(user);
        applyConfiguration(api, request);
        api.setIsActive(1);

        MonitoredApi savedApi = monitoredApiRepository.save(api);
        apiConfigVersionService.saveVersion(savedApi, normalizeEmail(email));
        auditService.logAction(
                savedApi,
                normalizeEmail(email),
                "API_CREATED",
                "Monitored API created"
        );
        return convertToResponse(savedApi);
    }

    // 2. Get all APIs belonging to the logged-in user
    @Transactional(readOnly = true)
    public List<MonitoredApiResponse> getMyApis(String email) {

        List<MonitoredApi> apis =
                monitoredApiRepository
                        .findAllByUser_EmailOrderByCreatedAtDesc(
                                normalizeEmail(email)
                        );

        return apis.stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MonitoredApiResponse> searchMyApis(
            String email,
            String keyword
    ) {
        if (keyword == null || keyword.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Search keyword cannot be empty"
            );
        }

        List<MonitoredApi> apis = monitoredApiRepository
                .findByUser_EmailAndApiNameContainingIgnoreCaseOrderByCreatedAtDesc(
                        normalizeEmail(email),
                        keyword.trim()
                );

        return apis.stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<MonitoredApiResponse> getMyApisSorted(
            String email,
            int page,
            int size,
            String sortBy,
            String direction,
            Integer active
    ) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be >= 0 and size must be between 1 and 100"
            );
        }

        if (!List.of("apiName", "createdAt", "apiId").contains(sortBy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sort field"
            );
        }

        Sort.Direction sortDirection;
        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Direction must be ASC or DESC"
            );
        }

        String normalizedEmail = email.trim().toLowerCase();
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        Page<MonitoredApi> apis;
        if (active == null) {
            apis = monitoredApiRepository.findAllByUser_Email(
                    normalizedEmail,
                    pageable
            );
        } else {
            if (active != 0 && active != 1) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Active must be 0 or 1"
                );
            }

            apis = monitoredApiRepository.findAllByUser_EmailAndIsActive(
                    normalizedEmail,
                    active,
                    pageable
            );
        }

        return apis.map(this::convertToResponse);
    }

    // 3. Get API by ID with ownership validation
    @Transactional(readOnly = true)
    public MonitoredApiResponse getApiById(
            Long apiId,
            String email
    ) {
        MonitoredApi api = findOwnedApi(email, apiId);
        return convertToResponse(api);
    }

    // 4. Update API configuration
    public MonitoredApiResponse updateApi(
            Long apiId,
            String email,
            CreateMonitoredApiRequest request
    ) {
        MonitoredApi api = findOwnedApi(email, apiId);

        applyConfiguration(api, request);

        MonitoredApi savedApi = monitoredApiRepository.save(api);
        apiConfigVersionService.saveVersion(savedApi, normalizeEmail(email));
        auditService.logAction(
                savedApi,
                normalizeEmail(email),
                "API_UPDATED",
                "Monitored API configuration updated"
        );
        return convertToResponse(savedApi);
    }

    // 5. Activate or deactivate monitoring
    public MonitoredApiResponse setApiActive(
            String email,
            Long apiId,
            boolean active
    ) {
        MonitoredApi api = findOwnedApi(email, apiId);
        boolean statusChanged = api.getIsActive() == null
                || api.getIsActive() != (active ? 1 : 0);
        api.setIsActive(active ? 1 : 0);

        MonitoredApi savedApi = monitoredApiRepository.save(api);
        if (statusChanged) {
            auditService.logAction(
                    savedApi,
                    normalizeEmail(email),
                    active ? "API_ACTIVATED" : "API_DEACTIVATED",
                    "API monitoring status changed"
            );
        }
        return convertToResponse(savedApi);
    }

    // 6. Delete API
    public void deleteApi(String email, Long apiId) {

        MonitoredApi api = findOwnedApi(email, apiId);

        monitoredApiRepository.delete(api);
    }

    // Find API only if it belongs to the logged-in user
    private MonitoredApi findOwnedApi(
            String email,
            Long apiId
    ) {
        return monitoredApiRepository
                .findByApiIdAndUser_Email(
                        apiId,
                        normalizeEmail(email)
                )
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Monitored API not found"
                        )
                );
    }

    // Apply API configuration
    private void applyConfiguration(
            MonitoredApi api,
            CreateMonitoredApiRequest request
    ) {
        boolean hasJsonPath = request.getExpectedJsonPath() != null
                && !request.getExpectedJsonPath().isBlank();
        boolean hasExpectedJsonValue = request.getExpectedJsonValue() != null;
        if (hasJsonPath != hasExpectedJsonValue) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Expected JSON path and value must be configured together"
            );
        }

        api.setApiName(request.getApiName().trim());
        api.setApiUrl(request.getApiUrl().trim());
        api.setHttpMethod(
                request.getHttpMethod().trim().toUpperCase()
        );
        api.setExpectedStatus(request.getExpectedStatus());
        api.setIntervalSeconds(request.getIntervalSeconds());
        api.setTimeoutSeconds(request.getTimeoutSeconds());
        api.setRetryAttempts(request.getRetryAttempts());
        api.setRequestHeaders(encryptionService.encrypt(request.getRequestHeaders()));
        api.setRequestBody(encryptionService.encrypt(request.getRequestBody()));
        api.setExpectedResponseText(request.getExpectedResponseText());
        api.setExpectedJsonPath(request.getExpectedJsonPath());
        api.setExpectedJsonValue(request.getExpectedJsonValue());
        api.setMaxResponseTimeMs(request.getMaxResponseTimeMs());
        api.setAlertEnabled(request.getAlertEnabled());
        api.setConsecutiveFailureThreshold(
                request.getConsecutiveFailureThreshold()
        );

        ApiAuthType authType = request.getAuthType() == null
                ? ApiAuthType.NONE
                : request.getAuthType();
        api.setAuthType(authType);
        api.setAuthUsername(request.getAuthUsername());
        api.setAuthHeaderName(request.getAuthHeaderName());

        if (authType == ApiAuthType.NONE) {
            api.setAuthSecret(null);
        } else if (request.getAuthSecret() != null
                && !request.getAuthSecret().isEmpty()) {
            api.setAuthSecret(
                    encryptionService.encrypt(request.getAuthSecret())
            );
        } else if (api.getApiId() == null) {
            api.setAuthSecret(null);
        }
    }

    // Normalize email
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    // Convert Entity into Response DTO
    private MonitoredApiResponse convertToResponse(
            MonitoredApi api
    ) {
        return new MonitoredApiResponse(
                api.getApiId(),
                api.getApiName(),
                api.getApiUrl(),
                api.getHttpMethod(),
                api.getExpectedStatus(),
                api.getIntervalSeconds(),
                api.getIsActive(),
                api.getCreatedAt(),
                api.getConsecutiveFailureThreshold()
        );
    }
}
