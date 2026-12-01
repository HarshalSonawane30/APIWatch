package com.apiwatch.repository;

import com.apiwatch.entity.ApiAuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApiAuditLogRepository
        extends JpaRepository<ApiAuditLog, Long> {

    List<ApiAuditLog>
    findAllByMonitoredApi_ApiIdOrderByCreatedAtDesc(Long apiId);

    List<ApiAuditLog>
    findAllByMonitoredApi_ApiIdAndMonitoredApi_User_EmailOrderByCreatedAtDesc(
            Long apiId,
            String email
    );

    Page<ApiAuditLog>
    findAllByMonitoredApi_ApiIdAndMonitoredApi_User_EmailOrderByCreatedAtDesc(
            Long apiId,
            String email,
            Pageable pageable
    );
}
