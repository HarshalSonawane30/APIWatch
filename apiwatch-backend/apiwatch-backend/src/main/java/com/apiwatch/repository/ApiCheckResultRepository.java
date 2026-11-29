
package com.apiwatch.repository;

import com.apiwatch.entity.ApiCheckResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApiCheckResultRepository
        extends JpaRepository<ApiCheckResult, Long> {

    List<ApiCheckResult>
    findAllByMonitoredApi_ApiIdOrderByCheckedAtDesc(Long apiId);

    Optional<ApiCheckResult>
    findFirstByMonitoredApi_ApiIdOrderByCheckedAtDesc(Long apiId);

    long countByMonitoredApi_ApiIdAndIsSuccess(
            Long apiId,
            Integer isSuccess
    );

    long countByMonitoredApi_User_EmailAndIsSuccess(
            String email,
            Integer isSuccess
    );
}
