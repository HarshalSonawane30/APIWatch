package com.apiwatch.service;

import com.apiwatch.entity.ApiAuditLog;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.dto.ApiAuditResponse;
import com.apiwatch.repository.ApiAuditLogRepository;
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
public class ApiAuditService {

    private final ApiAuditLogRepository repository;

    public ApiAuditService(ApiAuditLogRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void logAction(
            MonitoredApi api,
            String email,
            String action,
            String details
    ) {
        ApiAuditLog log = new ApiAuditLog();
        log.setMonitoredApi(api);
        log.setUserEmail(email);
        log.setAction(action);
        log.setDetails(details);
        repository.save(log);
    }

    @Transactional(readOnly = true)
    public List<ApiAuditResponse> getApiAuditHistory(Long apiId, String email) {
        return repository
                .findAllByMonitoredApi_ApiIdAndMonitoredApi_User_EmailOrderByCreatedAtDesc(
                        apiId,
                        email.trim().toLowerCase(java.util.Locale.ROOT)
                )
                .stream()
                .map(log -> new ApiAuditResponse(
                        log.getAuditId(),
                        log.getMonitoredApi().getApiId(),
                        log.getUserEmail(),
                        log.getAction(),
                        log.getDetails(),
                        log.getCreatedAt()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<ApiAuditResponse> getPaginatedAuditHistory(
            Long apiId,
            String email,
            int page,
            int size
    ) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination values"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
        return repository
                .findAllByMonitoredApi_ApiIdAndMonitoredApi_User_EmailOrderByCreatedAtDesc(
                        apiId,
                        email.trim().toLowerCase(java.util.Locale.ROOT),
                        pageable
                )
                .map(log -> new ApiAuditResponse(
                        log.getAuditId(),
                        log.getMonitoredApi().getApiId(),
                        log.getUserEmail(),
                        log.getAction(),
                        log.getDetails(),
                        log.getCreatedAt()
                ));
    }
}
