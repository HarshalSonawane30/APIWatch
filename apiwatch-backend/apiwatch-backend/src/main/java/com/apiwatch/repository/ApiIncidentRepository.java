package com.apiwatch.repository;

import com.apiwatch.entity.ApiIncident;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApiIncidentRepository
        extends JpaRepository<ApiIncident, Long> {

    Optional<ApiIncident>
    findFirstByMonitoredApi_ApiIdAndStatusOrderByStartedAtDesc(
            Long apiId,
            String status
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ApiIncident> findByIncidentIdAndMonitoredApi_User_Email(
            Long incidentId,
            String email
    );

    List<ApiIncident>
    findAllByMonitoredApi_User_EmailOrderByStartedAtDesc(
            String email
    );

    Page<ApiIncident>
    findAllByMonitoredApi_User_EmailAndStatusAndSeverityOrderByStartedAtDesc(
            String email,
            String status,
            String severity,
            Pageable pageable
    );

    Page<ApiIncident>
    findAllByMonitoredApi_User_EmailAndStatusOrderByStartedAtDesc(
            String email,
            String status,
            Pageable pageable
    );

    Page<ApiIncident>
    findAllByMonitoredApi_User_EmailAndSeverityOrderByStartedAtDesc(
            String email,
            String severity,
            Pageable pageable
    );

    Page<ApiIncident> findAllByMonitoredApi_User_EmailOrderByStartedAtDesc(
            String email,
            Pageable pageable
    );
}
