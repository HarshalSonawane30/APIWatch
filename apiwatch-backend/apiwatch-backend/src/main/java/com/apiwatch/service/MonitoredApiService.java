
package com.apiwatch.service;

import com.apiwatch.dto.CreateMonitoredApiRequest;
import com.apiwatch.dto.MonitoredApiResponse;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.entity.User;
import com.apiwatch.repository.MonitoredApiRepository;
import com.apiwatch.repository.UserRepository;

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

    public MonitoredApiService(
            MonitoredApiRepository monitoredApiRepository,
            UserRepository userRepository
    ) {
        this.monitoredApiRepository = monitoredApiRepository;
        this.userRepository = userRepository;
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

        return convertToResponse(
                monitoredApiRepository.save(api)
        );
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

        return convertToResponse(
                monitoredApiRepository.save(api)
        );
    }

    // 5. Activate or deactivate monitoring
    public MonitoredApiResponse setApiActive(
            String email,
            Long apiId,
            boolean active
    ) {
        MonitoredApi api = findOwnedApi(email, apiId);

        api.setIsActive(active ? 1 : 0);

        return convertToResponse(
                monitoredApiRepository.save(api)
        );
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
        api.setApiName(request.getApiName().trim());
        api.setApiUrl(request.getApiUrl().trim());
        api.setHttpMethod(
                request.getHttpMethod().trim().toUpperCase()
        );
        api.setExpectedStatus(request.getExpectedStatus());
        api.setIntervalSeconds(request.getIntervalSeconds());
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
                api.getCreatedAt()
        );
    }
}
