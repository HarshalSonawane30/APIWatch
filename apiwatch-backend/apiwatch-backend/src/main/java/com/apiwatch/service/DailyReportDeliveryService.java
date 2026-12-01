package com.apiwatch.service;

import com.apiwatch.entity.DailyReportDelivery;
import com.apiwatch.repository.DailyReportDeliveryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class DailyReportDeliveryService {

    private final DailyReportDeliveryRepository deliveryRepository;

    public DailyReportDeliveryService(
            DailyReportDeliveryRepository deliveryRepository
    ) {
        this.deliveryRepository = deliveryRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void claim(String email, LocalDate reportDate) {
        DailyReportDelivery delivery = new DailyReportDelivery();
        delivery.setUserEmail(email);
        delivery.setReportDate(reportDate);
        deliveryRepository.saveAndFlush(delivery);
    }
}
