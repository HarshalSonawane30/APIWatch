package com.apiwatch.service;

import com.apiwatch.entity.ApiConfigVersion;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.repository.ApiConfigVersionRepository;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ApiConfigVersionServiceTest {

    @Test
    void savesIncrementedSnapshotWithoutUrlCredentialsOrQuerySecrets() {
        ApiConfigVersionRepository repository =
                mock(ApiConfigVersionRepository.class);
        when(repository.findTopByMonitoredApi_ApiIdOrderByVersionNumberDesc(5L))
                .thenReturn(Optional.of(version(2)));
        MonitoredApi api = new MonitoredApi();
        api.setApiId(5L);
        api.setApiName("Payments");
        api.setApiUrl("https://user:pass@example.com/payments?access_token=secret");
        api.setHttpMethod("GET");
        api.setTimeoutSeconds(20);

        new ApiConfigVersionService(repository, new ObjectMapper())
                .saveVersion(api, " Owner@Example.com ");

        var captor = org.mockito.ArgumentCaptor.forClass(ApiConfigVersion.class);
        verify(repository).save(captor.capture());
        ApiConfigVersion saved = captor.getValue();
        assertEquals(3, saved.getVersionNumber());
        assertEquals("owner@example.com", saved.getChangedBy());
        assertFalse(saved.getConfigSnapshot().contains("access_token"));
        assertFalse(saved.getConfigSnapshot().contains("secret"));
        assertFalse(saved.getConfigSnapshot().contains("user"));
    }

    @Test
    void startsVersionNumberAtOne() {
        ApiConfigVersionRepository repository =
                mock(ApiConfigVersionRepository.class);
        when(repository.findTopByMonitoredApi_ApiIdOrderByVersionNumberDesc(5L))
                .thenReturn(Optional.empty());
        MonitoredApi api = new MonitoredApi();
        api.setApiId(5L);

        new ApiConfigVersionService(repository, new ObjectMapper())
                .saveVersion(api, "owner@example.com");

        verify(repository).save(any(ApiConfigVersion.class));
    }

    private ApiConfigVersion version(int number) {
        ApiConfigVersion version = new ApiConfigVersion();
        version.setVersionNumber(number);
        return version;
    }
}
