package com.apiwatch.service;

import com.apiwatch.repository.ApiConfigVersionRepository;
import com.apiwatch.repository.MonitoredApiRepository;
import com.apiwatch.repository.UserRepository;
import com.apiwatch.security.EncryptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MonitoredApiOwnershipTest {

    private MonitoredApiRepository apis;
    private MonitoredApiService service;

    @BeforeEach
    void setUp() {
        apis = mock(MonitoredApiRepository.class);
        service = new MonitoredApiService(
                apis,
                mock(UserRepository.class),
                mock(EncryptionService.class),
                mock(ApiAuditService.class),
                mock(ApiConfigVersionService.class)
        );
    }

    @Test
    void cannotReadAnotherUsersApi() {
        when(apis.findByApiIdAndUser_Email(12L, "attacker@example.com"))
                .thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> service.getApiById(12L, " Attacker@Example.com ")
        );

        assertEquals(404, error.getStatusCode().value());
    }

    @Test
    void cannotModifyAnotherUsersApi() {
        when(apis.findByApiIdAndUser_Email(12L, "attacker@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class,
                () -> service.updateApi(12L, "attacker@example.com", null));

        verify(apis, never()).save(any());
    }

    @Test
    void cannotDeleteAnotherUsersApi() {
        when(apis.findByApiIdAndUser_Email(12L, "attacker@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class,
                () -> service.deleteApi("attacker@example.com", 12L));

        verify(apis, never()).delete(any(com.apiwatch.entity.MonitoredApi.class));
    }
}
