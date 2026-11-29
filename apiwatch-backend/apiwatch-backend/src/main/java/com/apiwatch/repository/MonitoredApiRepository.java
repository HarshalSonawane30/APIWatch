
package com.apiwatch.repository;

import com.apiwatch.entity.MonitoredApi;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MonitoredApiRepository
        extends JpaRepository<MonitoredApi, Long> {

    // Get all APIs belonging to a particular user
    List<MonitoredApi> findAllByUser_EmailOrderByCreatedAtDesc(
            String email
    );

    List<MonitoredApi> findByUser_EmailAndApiNameContainingIgnoreCaseOrderByCreatedAtDesc(
            String email,
            String apiName
    );

    Page<MonitoredApi> findAllByUser_Email(
            String email,
            Pageable pageable
    );

    Page<MonitoredApi> findAllByUser_EmailAndIsActive(
            String email,
            Integer isActive,
            Pageable pageable
    );

    // Find an API only if it belongs to the logged-in user
    Optional<MonitoredApi> findByApiIdAndUser_Email(
            Long apiId,
            String email
    );

    // Check whether an API belongs to a particular user
    boolean existsByApiIdAndUser_Email(
            Long apiId,
            String email
    );

    @EntityGraph(attributePaths = {"user"})
    List<MonitoredApi> findAllByIsActive(Integer isActive);

    long countByUser_Email(String email);

    long countByUser_EmailAndIsActive(String email, Integer isActive);
}
