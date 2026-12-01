
package com.apiwatch.repository;

import com.apiwatch.entity.ApiCheckResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ApiCheckResultRepository
        extends JpaRepository<ApiCheckResult, Long> {

    List<ApiCheckResult>
    findAllByMonitoredApi_ApiIdOrderByCheckedAtDesc(Long apiId);

    Page<ApiCheckResult>
    findAllByMonitoredApi_ApiIdOrderByCheckedAtDesc(
            Long apiId,
            Pageable pageable
    );

    Page<ApiCheckResult>
    findAllByMonitoredApi_ApiIdAndCheckedAtBetweenOrderByCheckedAtDesc(
            Long apiId,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable
    );

    Page<ApiCheckResult>
    findAllByMonitoredApi_ApiIdAndIsSuccessOrderByCheckedAtDesc(
            Long apiId,
            Integer isSuccess,
            Pageable pageable
    );

    Optional<ApiCheckResult>
    findFirstByMonitoredApi_ApiIdOrderByCheckedAtDesc(Long apiId);

    List<ApiCheckResult>
    findTop20ByMonitoredApi_ApiIdOrderByCheckedAtDesc(Long apiId);

    List<ApiCheckResult>
    findAllByMonitoredApi_User_EmailAndCheckedAtGreaterThanEqualOrderByCheckedAtAsc(
            String email,
            LocalDateTime startDate
    );

    List<ApiCheckResult>
    findTop10001ByMonitoredApi_User_EmailAndCheckedAtBetweenOrderByCheckedAtAsc(
            String email,
            LocalDateTime startDate,
            LocalDateTime endDate
    );

    List<ApiCheckResult>
    findAllByMonitoredApi_ApiIdAndMonitoredApi_User_EmailAndCheckedAtGreaterThanEqualAndCheckedAtLessThan(
            Long apiId,
            String email,
            LocalDateTime startDate,
            LocalDateTime endDateExclusive
    );

    long countByMonitoredApi_ApiIdAndIsSuccess(
            Long apiId,
            Integer isSuccess
    );

    long countByMonitoredApi_User_EmailAndIsSuccess(
            String email,
            Integer isSuccess
    );

    long countByMonitoredApi_User_EmailAndIsSuccessAndCheckedAtAfter(
            String email,
            Integer isSuccess,
            LocalDateTime date
    );

    @Query("""
            SELECT COALESCE(AVG(r.responseTimeMs), 0.0)
            FROM ApiCheckResult r
            WHERE r.monitoredApi.user.email = :email
            """)
    Double getAverageResponseTimeByUserEmail(@Param("email") String email);
}
