package com.apiwatch.repository;

import com.apiwatch.entity.DailyReportDelivery;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DailyReportDeliveryRepository
        extends JpaRepository<DailyReportDelivery, Long> {
}
