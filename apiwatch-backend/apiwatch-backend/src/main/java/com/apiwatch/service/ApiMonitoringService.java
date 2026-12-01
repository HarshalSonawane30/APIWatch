
package com.apiwatch.service;

import com.apiwatch.entity.ApiCheckResult;
import com.apiwatch.entity.ApiAuthType;
import com.apiwatch.entity.MonitoredApi;
import com.jayway.jsonpath.JsonPath;
import com.jayway.jsonpath.PathNotFoundException;
import com.apiwatch.dto.ApiCheckHistoryResponse;
import com.apiwatch.dto.ApiHealthResponse;
import com.apiwatch.dto.ApiResponseTimeStatistics;
import com.apiwatch.dto.ApiResponseTimeTrendResponse;
import com.apiwatch.dto.ApiStatisticsResponse;
import com.apiwatch.dto.DashboardStatisticsResponse;
import com.apiwatch.dto.DailyMonitoringAnalyticsResponse;
import com.apiwatch.dto.MonitoringAnalyticsResponse;
import com.apiwatch.dto.SlaReportResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.apiwatch.repository.ApiCheckResultRepository;
import com.apiwatch.repository.MonitoredApiRepository;
import com.apiwatch.security.UrlSecurityService;
import com.apiwatch.security.EncryptionService;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Flow;

@Service
public class ApiMonitoringService {

    private static final Logger logger =
            LoggerFactory.getLogger(ApiMonitoringService.class);

    private final ApiCheckResultRepository resultRepository;
    private final MonitoredApiRepository apiRepository;
    private final EmailAlertService emailAlertService;
    private final ApiIncidentService incidentService;
    private final ObjectMapper objectMapper;
    private final UrlSecurityService urlSecurityService;
    private final EncryptionService encryptionService;
    private final NotificationPreferenceService notificationPreferenceService;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    public ApiMonitoringService(
            ApiCheckResultRepository resultRepository,
            MonitoredApiRepository apiRepository,
            EmailAlertService emailAlertService,
            ObjectMapper objectMapper,
            UrlSecurityService urlSecurityService,
            EncryptionService encryptionService
    ) {
        this(
                resultRepository,
                apiRepository,
                emailAlertService,
                null,
                objectMapper,
                urlSecurityService,
                encryptionService,
                null
        );
    }

    public ApiMonitoringService(
            ApiCheckResultRepository resultRepository,
            MonitoredApiRepository apiRepository,
            EmailAlertService emailAlertService,
            ApiIncidentService incidentService,
            ObjectMapper objectMapper,
            UrlSecurityService urlSecurityService,
            EncryptionService encryptionService
    ) {
        this(
                resultRepository,
                apiRepository,
                emailAlertService,
                incidentService,
                objectMapper,
                urlSecurityService,
                encryptionService,
                null
        );
    }

    @Autowired
    public ApiMonitoringService(
            ApiCheckResultRepository resultRepository,
            MonitoredApiRepository apiRepository,
            EmailAlertService emailAlertService,
            ApiIncidentService incidentService,
            ObjectMapper objectMapper,
            UrlSecurityService urlSecurityService,
            EncryptionService encryptionService,
            NotificationPreferenceService notificationPreferenceService
    ) {
        this.resultRepository = resultRepository;
        this.apiRepository = apiRepository;
        this.emailAlertService = emailAlertService;
        this.incidentService = incidentService;
        this.objectMapper = objectMapper;
        this.urlSecurityService = urlSecurityService;
        this.encryptionService = encryptionService;
        this.notificationPreferenceService = notificationPreferenceService;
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

        logger.info("Starting API check for API ID: {}", apiId);

        ApiCheckResult result = new ApiCheckResult();
        result.setMonitoredApi(api);

        long startTime = System.nanoTime();

        try {
            String requestBody = getDecryptedRequestBody(api);
            validateRequestBody(requestBody);

            // 2. Validate the destination before making a request
            urlSecurityService.validateUrl(api.getApiUrl());
            URI uri = URI.create(api.getApiUrl());

            // 3. Build HTTP request
            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                    .uri(uri)
                    .timeout(Duration.ofSeconds(api.getTimeoutSeconds()));

            String headersJson = getDecryptedRequestHeaders(api);
            ApiAuthType authType = api.getAuthType() == null
                    ? ApiAuthType.NONE
                    : api.getAuthType();
            if (headersJson != null && !headersJson.isBlank()) {
                Map<String, String> headers = objectMapper.readValue(
                        headersJson,
                        new TypeReference<Map<String, String>>() {}
                );

                for (Map.Entry<String, String> header : headers.entrySet()) {
                    String headerName = header.getKey();
                    String headerValue = header.getValue();

                    if (headerName == null || headerValue == null
                            || headerName.isBlank()
                            || headerName.contains("\r")
                            || headerName.contains("\n")
                            || headerValue.contains("\r")
                            || headerValue.contains("\n")) {
                        throw new IllegalArgumentException("Invalid request header");
                    }

                    if (headerName.equalsIgnoreCase("Host")
                            || headerName.equalsIgnoreCase("Connection")
                            || headerName.equalsIgnoreCase("Content-Length")
                            || headerName.equalsIgnoreCase("Transfer-Encoding")) {
                        throw new IllegalArgumentException(
                                "This request header is not allowed: " + headerName
                        );
                    }

                    if (authType != ApiAuthType.NONE
                            && headerName.equalsIgnoreCase("Authorization")) {
                        throw new IllegalArgumentException(
                                "Authorization must be configured using authType"
                        );
                    }

                    if (authType == ApiAuthType.API_KEY
                            && api.getAuthHeaderName() != null
                            && headerName.equalsIgnoreCase(api.getAuthHeaderName())) {
                        throw new IllegalArgumentException(
                                "The API key header must be configured using authHeaderName"
                        );
                    }

                    requestBuilder.header(headerName, headerValue);
                }
            }

            applyAuthentication(requestBuilder, api);

            String method = api.getHttpMethod().toUpperCase();
            boolean supportsBody = method.equals("POST")
                    || method.equals("PUT")
                    || method.equals("PATCH");

            if (requestBody != null && !requestBody.isBlank() && !supportsBody) {
                throw new IllegalArgumentException(
                        "Request body is not supported for " + method
                );
            }

            if (supportsBody && !requestBodyIsJsonHeaderPresent(api)) {
                requestBuilder.header("Content-Type", "application/json");
            }

            HttpRequest.BodyPublisher bodyPublisher =
                    supportsBody && requestBody != null && !requestBody.isBlank()
                            ? HttpRequest.BodyPublishers.ofString(requestBody)
                            : HttpRequest.BodyPublishers.noBody();

            HttpRequest request = requestBuilder
                    .method(method, bodyPublisher)
                    .build();

            // 4. Send request, retrying server errors and request exceptions.
            HttpResponse<String> response = null;
            Exception lastException = null;
            boolean isSafeToRetry = method.equals("GET")
                    || method.equals("HEAD")
                    || method.equals("PUT")
                    || method.equals("DELETE")
                    || method.equals("OPTIONS");
            int maxAttempts = isSafeToRetry
                    ? api.getRetryAttempts() + 1
                    : 1;

            for (int attempt = 1; attempt <= maxAttempts; attempt++) {
                try {
                    response = httpClient.send(
                            request,
                            limitedBodyHandler(1024 * 1024)
                    );

                    if (response.statusCode() < 500
                            || attempt == maxAttempts) {
                        break;
                    }
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    throw exception;
                } catch (Exception exception) {
                    lastException = exception;
                    if (attempt == maxAttempts) {
                        throw exception;
                    }
                }

                try {
                    Thread.sleep(1000L * attempt);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    throw exception;
                }
            }

            if (response == null && lastException != null) {
                throw lastException;
            }

            // 5. Measure response time
            long responseTime = (System.nanoTime() - startTime) / 1_000_000;

            int actualStatus = response.statusCode();

            result.setHttpStatus(actualStatus);

            String responseBody = response.body();
            if (responseBody != null) {
                int maxLength = 10000;
                if (responseBody.length() > maxLength) {
                    responseBody = responseBody.substring(0, maxLength)
                            + "... [TRUNCATED]";
                }
                result.setResponseBody(responseBody);
            }

            result.setResponseTimeMs(responseTime);

            // 6. Compare actual and expected status
            boolean statusMatches = actualStatus == api.getExpectedStatus();
            String expectedText = api.getExpectedResponseText();
            boolean bodyMatches = expectedText == null
                    || expectedText.isBlank()
                    || (response.body() != null
                    && response.body().contains(expectedText));
            boolean jsonMatches = validateJsonResponse(response.body(), api);
            boolean responseTimeWithinLimit =
                    isResponseTimeWithinLimit(responseTime, api);
            boolean success = statusMatches
                    && bodyMatches
                    && jsonMatches
                    && responseTimeWithinLimit;

            result.setIsSuccess(success ? 1 : 0);

            if (!statusMatches) {
                result.setErrorMessage(
                        "Expected HTTP " + api.getExpectedStatus()
                                + " but received HTTP " + actualStatus
                );
            } else if (!bodyMatches) {
                result.setErrorMessage(
                        "Expected response text was not found"
                );
            } else if (!jsonMatches) {
                result.setErrorMessage(
                        "Expected JSON value was not found at the configured path"
                );
            } else if (!responseTimeWithinLimit) {
                result.setErrorMessage(
                        "API response time exceeded configured threshold"
                );
            } else {
                result.setErrorMessage(null);
            }

        } catch (InterruptedException ex) {

            Thread.currentThread().interrupt();
            logger.warn("API check was interrupted. API ID: {}", apiId);

            result.setResponseTimeMs(
                    (System.nanoTime() - startTime) / 1_000_000
            );
            result.setIsSuccess(0);
            result.setErrorMessage("API check was interrupted");

        } catch (Exception ex) {

            logger.warn(
                    "API check failed. API ID: {}, failure type: {}",
                    apiId,
                    ex.getClass().getSimpleName()
            );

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

        if (Integer.valueOf(1).equals(savedResult.getIsSuccess())) {
            logger.info(
                    "API check completed. API ID: {}, status: {}, response time: {} ms",
                    apiId,
                    savedResult.getHttpStatus(),
                    savedResult.getResponseTimeMs()
            );
        } else {
            logger.warn(
                    "API check failed. API ID: {}, status: {}, response time: {} ms",
                    apiId,
                    savedResult.getHttpStatus(),
                    savedResult.getResponseTimeMs()
            );
        }

        if (savedResult.getIsSuccess() != null
                && savedResult.getIsSuccess() == 0
                && incidentService != null
                && hasConsecutiveFailures(api)) {
            incidentService.openIncident(
                    api,
                    "API failed " +
                            api.getConsecutiveFailureThreshold() +
                            " consecutive checks"
            );
        } else if (savedResult.getIsSuccess() != null
                && savedResult.getIsSuccess() == 1
                && incidentService != null) {
            boolean incidentResolved =
                    incidentService.resolveIncident(api);
            if (incidentResolved) {
                sendRecoveryAlertAfterCommit(api);
            }
        }

        if (shouldSendFailureAlert(savedResult.getIsSuccess(), api)) {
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

    private void sendRecoveryAlertAfterCommit(MonitoredApi api) {
        String recipient = api.getUser().getEmail();
        Runnable sendAlert = () -> {
            if (notificationPreferenceService == null
                    || notificationPreferenceService
                    .isRecoveryEmailEnabled(recipient)) {
                emailAlertService.sendRecoveryAlert(
                        recipient,
                        api.getApiName(),
                        api.getApiUrl()
                );
            }
        };

        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            sendAlert.run();
            return;
        }

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        sendAlert.run();
                    }
                }
        );
    }

    private boolean hasConsecutiveFailures(MonitoredApi api) {
        List<ApiCheckResult> recentResults =
                resultRepository.findTop20ByMonitoredApi_ApiIdOrderByCheckedAtDesc(
                        api.getApiId()
                );

        int threshold = api.getConsecutiveFailureThreshold() == null
                ? 3
                : api.getConsecutiveFailureThreshold();

        if (recentResults == null || recentResults.size() < threshold) {
            return false;
        }

        return recentResults.stream()
                .limit(threshold)
                .allMatch(result ->
                        result.getIsSuccess() != null
                                && result.getIsSuccess() == 0
                );
    }

    private void applyAuthentication(
            HttpRequest.Builder requestBuilder,
            MonitoredApi api
    ) {
        ApiAuthType authType = api.getAuthType();
        if (authType == null || authType == ApiAuthType.NONE) {
            return;
        }

        String secret = encryptionService.decrypt(api.getAuthSecret());
        if (secret == null || secret.isBlank()
                || secret.contains("\r") || secret.contains("\n")) {
            throw new IllegalArgumentException(
                    "Authentication credentials are missing or invalid"
            );
        }

        switch (authType) {
            case BEARER -> requestBuilder.setHeader(
                    "Authorization", "Bearer " + secret
            );
            case BASIC -> {
                String username = api.getAuthUsername();
                if (username == null || username.isBlank()
                        || username.contains(":")
                        || username.contains("\r")
                        || username.contains("\n")) {
                    throw new IllegalArgumentException(
                            "Basic authentication username is invalid"
                    );
                }

                String credentials = username + ":" + secret;
                String encoded = java.util.Base64.getEncoder().encodeToString(
                        credentials.getBytes(java.nio.charset.StandardCharsets.UTF_8)
                );
                requestBuilder.setHeader("Authorization", "Basic " + encoded);
            }
            case API_KEY -> {
                String headerName = api.getAuthHeaderName();
                if (headerName == null || !headerName.matches(
                        "[!#$%&'*+.^_`|~0-9A-Za-z-]+")) {
                    throw new IllegalArgumentException(
                            "Invalid API key header name"
                    );
                }
                if (isRestrictedRequestHeader(headerName)) {
                    throw new IllegalArgumentException(
                            "This authentication header is not allowed"
                    );
                }
                requestBuilder.setHeader(headerName, secret);
            }
            default -> throw new IllegalArgumentException(
                    "Unsupported authentication type"
            );
        }
    }

    private boolean isRestrictedRequestHeader(String headerName) {
        return headerName.equalsIgnoreCase("Host")
                || headerName.equalsIgnoreCase("Connection")
                || headerName.equalsIgnoreCase("Content-Length")
                || headerName.equalsIgnoreCase("Transfer-Encoding")
                || headerName.equalsIgnoreCase("Proxy-Authorization");
    }

    private boolean requestBodyIsJsonHeaderPresent(MonitoredApi api) {
        try {
            String headersJson = getDecryptedRequestHeaders(api);
            if (headersJson == null || headersJson.isBlank()) {
                return false;
            }

            Map<String, String> headers = objectMapper.readValue(
                    headersJson,
                    new TypeReference<Map<String, String>>() {}
            );

            return headers.keySet().stream()
                    .anyMatch(name -> name.equalsIgnoreCase("Content-Type"));
        } catch (Exception exception) {
            throw new IllegalArgumentException("Invalid request headers JSON");
        }
    }

    private String getDecryptedRequestHeaders(MonitoredApi api) {
        String storedHeaders = api.getRequestHeaders();
        if (storedHeaders == null || storedHeaders.isBlank()) {
            return storedHeaders;
        }
        if (storedHeaders.startsWith("v1:")) {
            return encryptionService.decrypt(storedHeaders);
        }

        // Upgrade legacy plaintext configuration when the API is next checked.
        api.setRequestHeaders(encryptionService.encrypt(storedHeaders));
        return storedHeaders;
    }

    private String getDecryptedRequestBody(MonitoredApi api) {
        String storedBody = api.getRequestBody();
        if (storedBody == null || storedBody.isBlank()) {
            return storedBody;
        }
        if (storedBody.startsWith("v1:")) {
            return encryptionService.decrypt(storedBody);
        }

        // Upgrade legacy plaintext configuration when the API is next checked.
        api.setRequestBody(encryptionService.encrypt(storedBody));
        return storedBody;
    }

    private boolean validateJsonResponse(
            String responseBody,
            MonitoredApi api
    ) {
        String path = api.getExpectedJsonPath();
        String expectedValue = api.getExpectedJsonValue();

        if (path == null || path.isBlank()) {
            return true;
        }
        if (responseBody == null || responseBody.isBlank()
                || expectedValue == null) {
            return false;
        }

        try {
            Object actualValue = JsonPath.read(responseBody, path);
            return String.valueOf(actualValue).equals(expectedValue);
        } catch (PathNotFoundException exception) {
            return false;
        } catch (Exception exception) {
            return false;
        }
    }

    private boolean isResponseTimeWithinLimit(
            long responseTimeMs,
            MonitoredApi api
    ) {
        Long limit = api.getMaxResponseTimeMs();
        return limit == null || responseTimeMs <= limit;
    }

    private boolean shouldSendFailureAlert(
            Integer isSuccess,
            MonitoredApi api
    ) {
        return Integer.valueOf(0).equals(isSuccess)
                && Integer.valueOf(1).equals(api.getAlertEnabled())
                && (notificationPreferenceService == null
                || notificationPreferenceService.isFailureEmailEnabled(
                        api.getUser().getEmail()
                ));
    }

    private void validateRequestBody(String requestBody) {
        if (requestBody == null || requestBody.isBlank()) {
            return;
        }

        if (requestBody.getBytes(java.nio.charset.StandardCharsets.UTF_8).length
                > 1024 * 1024) {
            throw new IllegalArgumentException(
                    "Request body cannot exceed 1 MB"
            );
        }

        try {
            objectMapper.readTree(requestBody);
        } catch (Exception exception) {
            throw new IllegalArgumentException(
                    "Request body must contain valid JSON"
            );
        }
    }

    private HttpResponse.BodyHandler<String> limitedBodyHandler(int maxBytes) {
        return responseInfo -> new HttpResponse.BodySubscriber<>() {
            private final ByteArrayOutputStream body = new ByteArrayOutputStream(
                    Math.min(maxBytes, 8192)
            );
            private final CompletableFuture<String> result =
                    new CompletableFuture<>();
            private Flow.Subscription subscription;
            private int receivedBytes;

            @Override
            public CompletionStage<String> getBody() {
                return result;
            }

            @Override
            public void onSubscribe(Flow.Subscription subscription) {
                this.subscription = subscription;
                subscription.request(1);
            }

            @Override
            public void onNext(List<ByteBuffer> buffers) {
                for (ByteBuffer buffer : buffers) {
                    int chunkSize = buffer.remaining();
                    if (chunkSize > maxBytes - receivedBytes) {
                        subscription.cancel();
                        result.completeExceptionally(new IllegalArgumentException(
                                "API response exceeded the allowed size"
                        ));
                        return;
                    }

                    byte[] chunk = new byte[chunkSize];
                    buffer.get(chunk);
                    body.write(chunk, 0, chunk.length);
                    receivedBytes += chunkSize;
                }
                subscription.request(1);
            }

            @Override
            public void onError(Throwable throwable) {
                result.completeExceptionally(throwable);
            }

            @Override
            public void onComplete() {
                result.complete(new String(
                        body.toByteArray(),
                        java.nio.charset.StandardCharsets.UTF_8
                ));
            }
        };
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
    public Page<ApiCheckHistoryResponse> getPaginatedApiHistory(
            Long apiId,
            String email,
            int page,
            int size
    ) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be >= 0 and size must be between 1 and 100"
            );
        }

        apiRepository.findByApiIdAndUser_Email(
                apiId,
                email.trim().toLowerCase()
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Monitored API not found"
        ));

        Pageable pageable = PageRequest.of(page, size);
        Page<ApiCheckResult> results = resultRepository
                .findAllByMonitoredApi_ApiIdOrderByCheckedAtDesc(
                        apiId,
                        pageable
                );

        return results.map(result -> new ApiCheckHistoryResponse(
                result.getResultId(),
                result.getMonitoredApi().getApiId(),
                result.getHttpStatus(),
                result.getResponseTimeMs(),
                result.getIsSuccess(),
                result.getErrorMessage(),
                result.getCheckedAt(),
                result.getResponseBody()
        ));
    }

    @Transactional(readOnly = true)
    public Page<ApiCheckHistoryResponse> getFilteredApiHistory(
            Long apiId,
            String email,
            LocalDate startDate,
            LocalDate endDate,
            int page,
            int size
    ) {
        if (startDate == null || endDate == null
                || startDate.isAfter(endDate)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid date range"
            );
        }

        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be >= 0 and size must be between 1 and 100"
            );
        }

        apiRepository.findByApiIdAndUser_Email(
                apiId,
                email.trim().toLowerCase()
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Monitored API not found"
        ));

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);
        Pageable pageable = PageRequest.of(page, size);

        Page<ApiCheckResult> results = resultRepository
                .findAllByMonitoredApi_ApiIdAndCheckedAtBetweenOrderByCheckedAtDesc(
                        apiId,
                        startDateTime,
                        endDateTime,
                        pageable
                );

        return results.map(result -> new ApiCheckHistoryResponse(
                result.getResultId(),
                result.getMonitoredApi().getApiId(),
                result.getHttpStatus(),
                result.getResponseTimeMs(),
                result.getIsSuccess(),
                result.getErrorMessage(),
                result.getCheckedAt(),
                result.getResponseBody()
        ));
    }

    @Transactional(readOnly = true)
    public Page<ApiCheckHistoryResponse> getHistoryByStatus(
            Long apiId,
            String email,
            String status,
            int page,
            int size
    ) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination values"
            );
        }

        apiRepository.findByApiIdAndUser_Email(
                apiId,
                email.trim().toLowerCase()
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Monitored API not found"
        ));

        if (status == null || status.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status must be ALL, SUCCESS, or FAILED"
            );
        }

        String normalizedStatus = status.trim().toUpperCase();
        Pageable pageable = PageRequest.of(page, size);
        Page<ApiCheckResult> results;

        if ("SUCCESS".equals(normalizedStatus)) {
            results = resultRepository
                    .findAllByMonitoredApi_ApiIdAndIsSuccessOrderByCheckedAtDesc(
                            apiId,
                            1,
                            pageable
                    );
        } else if ("FAILED".equals(normalizedStatus)) {
            results = resultRepository
                    .findAllByMonitoredApi_ApiIdAndIsSuccessOrderByCheckedAtDesc(
                            apiId,
                            0,
                            pageable
                    );
        } else if ("ALL".equals(normalizedStatus)) {
            results = resultRepository
                    .findAllByMonitoredApi_ApiIdOrderByCheckedAtDesc(
                            apiId,
                            pageable
                    );
        } else {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status must be ALL, SUCCESS, or FAILED"
            );
        }

        return results.map(result -> new ApiCheckHistoryResponse(
                result.getResultId(),
                result.getMonitoredApi().getApiId(),
                result.getHttpStatus(),
                result.getResponseTimeMs(),
                result.getIsSuccess(),
                result.getErrorMessage(),
                result.getCheckedAt(),
                result.getResponseBody()
        ));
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
    public SlaReportResponse getSlaReport(
            Long apiId,
            String email,
            LocalDate startDate,
            LocalDate endDate,
            double targetSla
    ) {
        if (startDate == null || endDate == null
                || endDate.isBefore(startDate)
                || !Double.isFinite(targetSla)
                || targetSla <= 0.0
                || targetSla > 100.0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid SLA report parameters"
            );
        }

        String normalizedEmail = email.trim().toLowerCase(java.util.Locale.ROOT);
        apiRepository.findByApiIdAndUser_Email(apiId, normalizedEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Monitored API not found"
                ));

        List<ApiCheckResult> results = resultRepository
                .findAllByMonitoredApi_ApiIdAndMonitoredApi_User_EmailAndCheckedAtGreaterThanEqualAndCheckedAtLessThan(
                        apiId,
                        normalizedEmail,
                        startDate.atStartOfDay(),
                        endDate.plusDays(1).atStartOfDay()
                );

        long total = results.size();
        long successful = results.stream()
                .filter(result -> Integer.valueOf(1).equals(result.getIsSuccess()))
                .count();
        long failed = total - successful;
        double exactUptime = total == 0
                ? 0.0
                : successful * 100.0 / total;
        double reportedUptime = Math.round(exactUptime * 100.0) / 100.0;

        return new SlaReportResponse(
                apiId,
                startDate,
                endDate,
                total,
                successful,
                failed,
                reportedUptime,
                targetSla,
                total > 0 && exactUptime >= targetSla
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

        LocalDateTime last24Hours = LocalDateTime.now().minusHours(24);
        long failedChecksLast24Hours = resultRepository
                .countByMonitoredApi_User_EmailAndIsSuccessAndCheckedAtAfter(
                        normalizedEmail,
                        0,
                        last24Hours
                );
        Double averageResponseTime =
                resultRepository.getAverageResponseTimeByUserEmail(
                        normalizedEmail
                );

        return new DashboardStatisticsResponse(
                totalApis,
                activeApis,
                inactiveApis,
                totalChecks,
                successfulChecks,
                failedChecks,
                uptimePercentage,
                averageResponseTime == null ? 0.0 : averageResponseTime,
                failedChecksLast24Hours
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

    @Transactional(readOnly = true)
    public ApiResponseTimeStatistics getResponseTimeStatistics(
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

        var results = resultRepository
                .findAllByMonitoredApi_ApiIdOrderByCheckedAtDesc(apiId);

        long[] responseTimes = results.stream()
                .map(ApiCheckResult::getResponseTimeMs)
                .filter(time -> time != null)
                .mapToLong(Long::longValue)
                .toArray();

        long totalSamples = responseTimes.length;
        if (totalSamples == 0) {
            return new ApiResponseTimeStatistics(
                    apiId,
                    0L,
                    0.0,
                    null,
                    null
            );
        }

        double average = java.util.Arrays.stream(responseTimes)
                .average()
                .orElse(0.0);
        long minimum = java.util.Arrays.stream(responseTimes)
                .min()
                .orElse(0L);
        long maximum = java.util.Arrays.stream(responseTimes)
                .max()
                .orElse(0L);
        average = Math.round(average * 100.0) / 100.0;

        return new ApiResponseTimeStatistics(
                apiId,
                totalSamples,
                average,
                minimum,
                maximum
        );
    }

    @Transactional(readOnly = true)
    public List<ApiResponseTimeTrendResponse> getResponseTimeTrend(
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

        return resultRepository
                .findAllByMonitoredApi_ApiIdOrderByCheckedAtDesc(apiId)
                .stream()
                .map(result -> new ApiResponseTimeTrendResponse(
                        result.getCheckedAt(),
                        result.getResponseTimeMs(),
                        result.getHttpStatus(),
                        result.getIsSuccess()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public MonitoringAnalyticsResponse getAnalytics(String email) {
        String normalizedEmail = email.trim().toLowerCase();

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

        double successPercentage = totalChecks == 0
                ? 0.0
                : successfulChecks * 100.0 / totalChecks;
        double failurePercentage = totalChecks == 0
                ? 0.0
                : failedChecks * 100.0 / totalChecks;

        Double averageResponseTime =
                resultRepository.getAverageResponseTimeByUserEmail(
                        normalizedEmail
                );

        return new MonitoringAnalyticsResponse(
                totalChecks,
                successfulChecks,
                failedChecks,
                successPercentage,
                failurePercentage,
                averageResponseTime == null ? 0.0 : averageResponseTime
        );
    }

    @Transactional(readOnly = true)
    public List<DailyMonitoringAnalyticsResponse> getDailyAnalytics(String email) {
        String normalizedEmail = email.trim().toLowerCase();
        LocalDateTime startDate = LocalDate.now()
                .minusDays(29)
                .atStartOfDay();

        List<ApiCheckResult> results = resultRepository
                .findAllByMonitoredApi_User_EmailAndCheckedAtGreaterThanEqualOrderByCheckedAtAsc(
                        normalizedEmail,
                        startDate
                );

        Map<LocalDate, List<ApiCheckResult>> groupedResults = results.stream()
                .filter(result -> result.getCheckedAt() != null)
                .collect(Collectors.groupingBy(
                        result -> result.getCheckedAt().toLocalDate(),
                        TreeMap::new,
                        Collectors.toList()
                ));

        List<DailyMonitoringAnalyticsResponse> analytics = new ArrayList<>();
        groupedResults.forEach((date, dailyResults) -> {
            long total = dailyResults.size();
            long successful = dailyResults.stream()
                    .filter(result -> Integer.valueOf(1).equals(result.getIsSuccess()))
                    .count();
            long failed = total - successful;
            double averageResponseTime = dailyResults.stream()
                    .map(ApiCheckResult::getResponseTimeMs)
                    .filter(responseTime -> responseTime != null)
                    .mapToLong(Long::longValue)
                    .average()
                    .orElse(0.0);

            analytics.add(new DailyMonitoringAnalyticsResponse(
                    date,
                    total,
                    successful,
                    failed,
                    averageResponseTime
            ));
        });

        return analytics;
    }
}
