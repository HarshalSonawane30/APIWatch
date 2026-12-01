package com.apiwatch.repository;

import com.apiwatch.entity.ApiTagMapping;
import com.apiwatch.entity.ApiTagMappingId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApiTagMappingRepository
        extends JpaRepository<ApiTagMapping, ApiTagMappingId> {

    boolean existsByMonitoredApi_ApiIdAndApiTag_TagId(Long apiId, Long tagId);

    long deleteByMonitoredApi_ApiIdAndApiTag_TagId(Long apiId, Long tagId);

    long deleteAllByApiTag_TagId(Long tagId);

    long deleteAllByMonitoredApi_ApiId(Long apiId);
}
