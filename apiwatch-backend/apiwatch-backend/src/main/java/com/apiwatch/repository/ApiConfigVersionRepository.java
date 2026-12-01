package com.apiwatch.repository;

import com.apiwatch.entity.ApiConfigVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApiConfigVersionRepository
        extends JpaRepository<ApiConfigVersion, Long> {

    Optional<ApiConfigVersion>
    findTopByMonitoredApi_ApiIdOrderByVersionNumberDesc(Long apiId);

    List<ApiConfigVersion>
    findAllByMonitoredApi_ApiIdAndMonitoredApi_User_EmailOrderByVersionNumberDesc(
            Long apiId,
            String email
    );
}
