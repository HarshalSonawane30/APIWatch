package com.apiwatch.service;

import com.apiwatch.entity.ApiCheckResult;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.entity.User;
import com.apiwatch.repository.ApiCheckResultRepository;
import com.apiwatch.repository.MonitoredApiRepository;
import com.apiwatch.security.EncryptionService;
import com.apiwatch.security.UrlSecurityService;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ApiMonitoringResponseValidationTest {

    private static final String JSON_BODY = "{\"id\":101,\"status\":\"success\"}";

    @Test
    void acceptsCorrectJsonPathValue() throws Exception {
        CheckFixture fixture = fixture(JSON_BODY, 200, 3000L, 1);
        fixture.api().setExpectedJsonPath("$.status");
        fixture.api().setExpectedJsonValue("success");

        ApiCheckResult result = fixture.run();

        assertEquals(1, result.getIsSuccess());
        assertEquals(null, result.getErrorMessage());
    }

    @Test
    void rejectsIncorrectJsonPathValue() throws Exception {
        CheckFixture fixture = fixture(JSON_BODY, 200, 3000L, 1);
        fixture.api().setExpectedJsonPath("$.status");
        fixture.api().setExpectedJsonValue("pending");

        ApiCheckResult result = fixture.run();

        assertEquals(0, result.getIsSuccess());
        assertEquals(
                "Expected JSON value was not found at the configured path",
                result.getErrorMessage()
        );
    }

    @Test
    void marksCheckFailedWhenResponseTimeExceedsLimit() throws Exception {
        CheckFixture fixture = fixture(JSON_BODY, 200, 1L, 1, 75);

        ApiCheckResult result = fixture.run();

        assertEquals(0, result.getIsSuccess());
        assertEquals(
                "API response time exceeded configured threshold",
                result.getErrorMessage()
        );
    }

    @Test
    void doesNotSendFailureEmailWhenAlertsAreDisabled() throws Exception {
        CheckFixture fixture = fixture(JSON_BODY, 201, 3000L, 0);

        ApiCheckResult result = fixture.run();

        assertEquals(0, result.getIsSuccess());
        verify(fixture.emailAlertService(), never()).sendFailureAlert(
                any(), any(), any(), any(), any(), any()
        );
    }

    private CheckFixture fixture(
            String body,
            int expectedStatus,
            long maxResponseTimeMs,
            int alertEnabled
    ) throws Exception {
        return fixture(body, expectedStatus, maxResponseTimeMs, alertEnabled, 0);
    }

    private CheckFixture fixture(
            String body,
            int expectedStatus,
            long maxResponseTimeMs,
            int alertEnabled,
            long responseDelayMs
    ) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        byte[] bodyBytes = body.getBytes(StandardCharsets.UTF_8);
        server.createContext("/check", exchange -> {
            if (responseDelayMs > 0) {
                try {
                    Thread.sleep(responseDelayMs);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                }
            }
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bodyBytes.length);
            exchange.getResponseBody().write(bodyBytes);
            exchange.close();
        });
        server.start();

        MonitoredApi api = new MonitoredApi();
        api.setApiId(77L);
        api.setApiName("Response validation test");
        api.setApiUrl("http://127.0.0.1:" + server.getAddress().getPort() + "/check");
        api.setHttpMethod("GET");
        api.setExpectedStatus(expectedStatus);
        api.setIntervalSeconds(60);
        api.setTimeoutSeconds(5);
        api.setRetryAttempts(0);
        api.setMaxResponseTimeMs(maxResponseTimeMs);
        api.setAlertEnabled(alertEnabled);
        api.setIsActive(1);
        User user = new User();
        user.setEmail("response-test@example.com");
        api.setUser(user);

        ApiCheckResultRepository resultRepository = mock(ApiCheckResultRepository.class);
        when(resultRepository.save(any(ApiCheckResult.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        MonitoredApiRepository apiRepository = mock(MonitoredApiRepository.class);
        when(apiRepository.findByApiIdAndUser_Email(
                77L, "response-test@example.com"
        )).thenReturn(Optional.of(api));
        EmailAlertService emailAlertService = mock(EmailAlertService.class);

        ApiMonitoringService service = new ApiMonitoringService(
                resultRepository,
                apiRepository,
                emailAlertService,
                mock(ObjectMapper.class),
                mock(UrlSecurityService.class),
                mock(EncryptionService.class)
        );

        return new CheckFixture(server, service, api, emailAlertService);
    }

    private record CheckFixture(
            HttpServer server,
            ApiMonitoringService service,
            MonitoredApi api,
            EmailAlertService emailAlertService
    ) {
        ApiCheckResult run() {
            try {
                return service.checkApi(api.getApiId(), api.getUser().getEmail());
            } finally {
                server.stop(0);
            }
        }
    }
}
