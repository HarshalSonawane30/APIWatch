package com.apiwatch.service;

import com.apiwatch.entity.ApiAuditLog;
import com.apiwatch.repository.ApiAuditLogRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ApiAuditServiceTest {

    @Test
    void auditHistoryUsesApiAndOwnerScope() {
        ApiAuditLogRepository repository = mock(ApiAuditLogRepository.class);
        when(repository
                .findAllByMonitoredApi_ApiIdAndMonitoredApi_User_EmailOrderByCreatedAtDesc(
                        4L,
                        "owner@example.com"
                )).thenReturn(List.of());

        var history = new ApiAuditService(repository)
                .getApiAuditHistory(4L, " Owner@Example.com ");

        assertEquals(0, history.size());
        verify(repository)
                .findAllByMonitoredApi_ApiIdAndMonitoredApi_User_EmailOrderByCreatedAtDesc(
                        eq(4L),
                        eq("owner@example.com")
                );
    }

    @Test
    void paginatesAuditHistoryForNormalizedOwner() {
        ApiAuditLogRepository repository = mock(ApiAuditLogRepository.class);
        var pageable = PageRequest.of(1, 5, Sort.by(Sort.Direction.DESC, "createdAt"));
        when(repository
                .findAllByMonitoredApi_ApiIdAndMonitoredApi_User_EmailOrderByCreatedAtDesc(
                        4L,
                        "owner@example.com",
                        pageable
                )).thenReturn(new PageImpl<>(List.of(), pageable, 6));

        var page = new ApiAuditService(repository)
                .getPaginatedAuditHistory(4L, " Owner@Example.com ", 1, 5);

        assertEquals(6, page.getTotalElements());
        assertEquals(1, page.getNumber());
        assertEquals(5, page.getSize());
        verify(repository)
                .findAllByMonitoredApi_ApiIdAndMonitoredApi_User_EmailOrderByCreatedAtDesc(
                        eq(4L),
                        eq("owner@example.com"),
                        eq(pageable)
                );
    }

    @Test
    void rejectsInvalidAuditPagination() {
        var service = new ApiAuditService(mock(ApiAuditLogRepository.class));
        assertThrows(ResponseStatusException.class,
                () -> service.getPaginatedAuditHistory(4L, "owner@example.com", 0, 101));
    }
}
