package com.apiwatch.service;

import com.apiwatch.dto.ApiConfigVersionResponse;
import com.apiwatch.entity.ApiConfigVersion;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.repository.ApiConfigVersionRepository;
import tools.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ApiConfigVersionService {

    private final ApiConfigVersionRepository repository;
    private final ObjectMapper objectMapper;

    public ApiConfigVersionService(
            ApiConfigVersionRepository repository,
            ObjectMapper objectMapper
    ) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void saveVersion(MonitoredApi api, String email) {
        int nextVersion = repository
                .findTopByMonitoredApi_ApiIdOrderByVersionNumberDesc(api.getApiId())
                .map(version -> version.getVersionNumber() + 1)
                .orElse(1);

        Map<String, Object> snapshot = new LinkedHashMap<>();
        snapshot.put("apiName", api.getApiName());
        snapshot.put("apiUrl", safeApiUrl(api.getApiUrl()));
        snapshot.put("httpMethod", api.getHttpMethod());
        snapshot.put("expectedStatus", api.getExpectedStatus());
        snapshot.put("intervalSeconds", api.getIntervalSeconds());
        snapshot.put("timeoutSeconds", api.getTimeoutSeconds());
        snapshot.put("retryAttempts", api.getRetryAttempts());
        snapshot.put("expectedResponseText", api.getExpectedResponseText());

        try {
            ApiConfigVersion version = new ApiConfigVersion();
            version.setMonitoredApi(api);
            version.setVersionNumber(nextVersion);
            version.setConfigSnapshot(objectMapper.writeValueAsString(snapshot));
            version.setChangedBy(email.trim().toLowerCase(java.util.Locale.ROOT));
            repository.save(version);
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to save API configuration version",
                    exception
            );
        }
    }

    @Transactional(readOnly = true)
    public List<ApiConfigVersionResponse> getVersions(Long apiId, String email) {
        return repository
                .findAllByMonitoredApi_ApiIdAndMonitoredApi_User_EmailOrderByVersionNumberDesc(
                        apiId,
                        email.trim().toLowerCase(java.util.Locale.ROOT)
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ApiConfigVersionResponse toResponse(ApiConfigVersion version) {
        return new ApiConfigVersionResponse(
                version.getVersionId(),
                version.getVersionNumber(),
                version.getConfigSnapshot(),
                version.getChangedBy(),
                version.getCreatedAt()
        );
    }

    private String safeApiUrl(String apiUrl) {
        if (apiUrl == null || apiUrl.isBlank()) {
            return apiUrl;
        }
        try {
            URI uri = URI.create(apiUrl);
            return new URI(
                    uri.getScheme(),
                    null,
                    uri.getHost(),
                    uri.getPort(),
                    uri.getPath(),
                    null,
                    null
            ).toASCIIString();
        } catch (Exception exception) {
            return "[REDACTED]";
        }
    }
}
