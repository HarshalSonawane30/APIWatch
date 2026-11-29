
package com.apiwatch.service;

import com.apiwatch.entity.ApiCheckResult;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.dto.ApiCheckHistoryResponse;
import com.apiwatch.dto.ApiHealthResponse;
import com.apiwatch.dto.ApiStatisticsResponse;
import com.apiwatch.dto.DashboardStatisticsResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.apiwatch.repository.ApiCheckResultRepository;
import com.apiwatch.repository.MonitoredApiRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.net.InetAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Service
public class ApiMonitoringService {

    private static final Logger logger =
            LoggerFactory.getLogger(ApiMonitoringService.class);

    private final ApiCheckResultRepository resultRepository;
    private final MonitoredApiRepository apiRepository;
    private final EmailAlertService emailAlertService;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    public ApiMonitoringService(
            ApiCheckResultRepository resultRepository,
            MonitoredApiRepository apiRepository,
            EmailAlertService emailAlertService
    ) {
        this.resultRepository = resultRepository;
        this.apiRepository = apiRepository;
        this.emailAlertService = emailAlertService;
    }

    @Transactional
    public ApiCheckResult checkApi(Long apiId, String email) {

        // 1. Find API belonging to the logged-in user
        MonitoredApi api = apiRepository
                .findByApiIdAndUser_Email(apiId, email.trim().toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Monitored API not found"
                ));

        if (api.getIsActive() == null || api.getIsActive() != 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "This API is inactive"
            );
        }

        ApiCheckResult result = new ApiCheckResult();
        result.setMonitoredApi(api);

        long startTime = System.nanoTime();

        try {
            // 2. Validate the destination before making a request
            URI uri = URI.create(api.getApiUrl());

            if (!"http".equalsIgnoreCase(uri.getScheme())
                    && !"https".equalsIgnoreCase(uri.getScheme())) {
                throw new IllegalArgumentException("Only HTTP and HTTPS URLs are allowed");
            }

            String host = uri.getHost();

            if (host == null || host.isBlank()) {
                throw new IllegalArgumentException("Invalid API hostname");
            }

            for (InetAddress address : InetAddress.getAllByName(host)) {
                if (address.isAnyLocalAddress()
                        || address.isLoopbackAddress()
                        || address.isLinkLocalAddress()
                        || address.isSiteLocalAddress()
                        || address.isMulticastAddress()) {
                    throw new IllegalArgumentException(
                            "Private or local network addresses are not allowed"
                    );
                }
            }

            // 3. Build HTTP request
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .timeout(Duration.ofSeconds(10))
                    .method(
                            api.getHttpMethod(),
                            HttpRequest.BodyPublishers.noBody()
                    )
                    .build();

            // 4. Send request
            HttpResponse<Void> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.discarding()
            );

            // 5. Measure response time
            long responseTime = (System.nanoTime() - startTime) / 1_000_000;

            int actualStatus = response.statusCode();

            result.setHttpStatus(actualStatus);
            result.setResponseTimeMs(responseTime);

            // 6. Compare actual and expected status
            boolean success = actualStatus == api.getExpectedStatus();

            result.setIsSuccess(success ? 1 : 0);

            if (!success) {
                result.setErrorMessage(
                        "Expected HTTP " + api.getExpectedStatus()
                                + " but received HTTP " + actualStatus
                );
            }

        } catch (InterruptedException ex) {

            Thread.currentThread().interrupt();

            result.setResponseTimeMs(
                    (System.nanoTime() - startTime) / 1_000_000
            );
            result.setIsSuccess(0);
            result.setErrorMessage("API check was interrupted");

        } catch (Exception ex) {

            result.setResponseTimeMs(
                    (System.nanoTime() - startTime) / 1_000_000
            );
            result.setIsSuccess(0);

            String message = ex.getMessage() == null
                    ? "Unable to reach API"
                    : ex.getMessage();

            result.setErrorMessage(
                    message.length() > 2000
                            ? message.substring(0, 2000)
                            : message
            );
        }

        // 7. Save result in Oracle
        ApiCheckResult savedResult = resultRepository.save(result);

        if (savedResult.getIsSuccess() != null
                && savedResult.getIsSuccess() == 0) {
            try {
                emailAlertService.sendFailureAlert(
                        api.getApiId(),
                        api.getUser().getEmail(),
                        api.getApiName(),
                        api.getApiUrl(),
                        savedResult.getHttpStatus(),
                        savedResult.getErrorMessage()
                );
            } catch (Exception ex) {
                // Email failure must not interrupt API monitoring.
                logger.error(
                        "Unable to send failure alert for API ID: {}",
                        api.getApiId(),
                        ex
                );
            }
        }

        return savedResult;
    }

    @Transactional(readOnly = true)
    public List<ApiCheckHistoryResponse> getApiHistory(Long apiId, String email) {
        String normalizedEmail = email.trim().toLowerCase();
        apiRepository.findByApiIdAndUser_Email(apiId, normalizedEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Monitored API not found"
                ));

        return resultRepository
                .findAllByMonitoredApi_ApiIdOrderByCheckedAtDesc(apiId)
                .stream()
                .map(ApiCheckHistoryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ApiStatisticsResponse getApiStatistics(
            Long apiId,
            String email
    ) {
        apiRepository.findByApiIdAndUser_Email(
                apiId,
                email.trim().toLowerCase()
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Monitored API not found"
        ));

        long successfulChecks = resultRepository
                .countByMonitoredApi_ApiIdAndIsSuccess(apiId, 1);

        long failedChecks = resultRepository
                .countByMonitoredApi_ApiIdAndIsSuccess(apiId, 0);

        long totalChecks = successfulChecks + failedChecks;

        double uptimePercentage = totalChecks == 0
                ? 0.0
                : (successfulChecks * 100.0) / totalChecks;

        uptimePercentage = Math.round(uptimePercentage * 100.0) / 100.0;

        return new ApiStatisticsResponse(
                apiId,
                totalChecks,
                successfulChecks,
                failedChecks,
                uptimePercentage
        );
    }

    @Transactional(readOnly = true)
    public DashboardStatisticsResponse getDashboardStatistics(String email) {
        String normalizedEmail = email.trim().toLowerCase();

        long totalApis = apiRepository.countByUser_Email(normalizedEmail);
        long activeApis = apiRepository.countByUser_EmailAndIsActive(
                normalizedEmail,
                1
        );
        long inactiveApis = totalApis - activeApis;

        long successfulChecks = resultRepository
                .countByMonitoredApi_User_EmailAndIsSuccess(
                        normalizedEmail,
                        1
                );
        long failedChecks = resultRepository
                .countByMonitoredApi_User_EmailAndIsSuccess(
                        normalizedEmail,
                        0
                );

        long totalChecks = successfulChecks + failedChecks;
        double uptimePercentage = totalChecks == 0
                ? 0.0
                : (successfulChecks * 100.0) / totalChecks;
        uptimePercentage = Math.round(uptimePercentage * 100.0) / 100.0;

        return new DashboardStatisticsResponse(
                totalApis,
                activeApis,
                inactiveApis,
                totalChecks,
                successfulChecks,
                failedChecks,
                uptimePercentage
        );
    }

    @Transactional(readOnly = true)
    public List<ApiHealthResponse> getAllApiHealth(String email) {
        String normalizedEmail = email.trim().toLowerCase();
        List<MonitoredApi> apis =
                apiRepository.findAllByUser_EmailOrderByCreatedAtDesc(
                        normalizedEmail
                );

        List<ApiHealthResponse> healthList = new ArrayList<>();

        for (MonitoredApi api : apis) {
            var latestResult = resultRepository
                    .findFirstByMonitoredApi_ApiIdOrderByCheckedAtDesc(
                            api.getApiId()
                    );

            String healthStatus;
            Integer httpStatus = null;
            Long responseTime = null;
            java.time.LocalDateTime checkedAt = null;
            String errorMessage = null;

            if (api.getIsActive() == null || api.getIsActive() != 1) {
                healthStatus = "INACTIVE";
            } else if (latestResult.isEmpty()) {
                healthStatus = "UNKNOWN";
            } else {
                var result = latestResult.get();
                healthStatus = result.getIsSuccess() != null
                        && result.getIsSuccess() == 1
                        ? "UP"
                        : "DOWN";
                httpStatus = result.getHttpStatus();
                responseTime = result.getResponseTimeMs();
                checkedAt = result.getCheckedAt();
                errorMessage = result.getErrorMessage();
            }

            healthList.add(new ApiHealthResponse(
                    api.getApiId(),
                    api.getApiName(),
                    healthStatus,
                    httpStatus,
                    responseTime,
                    checkedAt,
                    errorMessage
            ));
        }

        return healthList;
    }
}
