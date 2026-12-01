package com.apiwatch.service;

import com.apiwatch.repository.ApiCheckResultRepository;
import com.apiwatch.repository.MonitoredApiRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Locale;

@Service
public class ScheduledReportService {

    private static final ZoneId REPORT_ZONE = ZoneId.of("Asia/Kolkata");

    private final ApiCheckResultRepository resultRepository;
    private final MonitoredApiRepository apiRepository;
    private final DailyReportDeliveryService deliveryService;
    private final EmailAlertService emailAlertService;
    private final NotificationPreferenceService notificationPreferenceService;

    @Autowired
    public ScheduledReportService(
            ApiCheckResultRepository resultRepository,
            MonitoredApiRepository apiRepository,
            DailyReportDeliveryService deliveryService,
            EmailAlertService emailAlertService
    ) {
        this(resultRepository, apiRepository, deliveryService, emailAlertService, null);
    }

    public ScheduledReportService(
            ApiCheckResultRepository resultRepository,
            MonitoredApiRepository apiRepository,
            DailyReportDeliveryService deliveryService,
            EmailAlertService emailAlertService,
            NotificationPreferenceService notificationPreferenceService
    ) {
        this.resultRepository = resultRepository;
        this.apiRepository = apiRepository;
        this.deliveryService = deliveryService;
        this.emailAlertService = emailAlertService;
        this.notificationPreferenceService = notificationPreferenceService;
    }

    public void sendDailyReport() {
        LocalDate reportDate = LocalDate.now(REPORT_ZONE);
        LocalDateTime start = LocalDateTime.now(REPORT_ZONE).minusDays(1);

        apiRepository.findDistinctOwnerEmails().stream()
                .map(email -> email.trim().toLowerCase(Locale.ROOT))
                .distinct()
                .forEach(email -> sendReportIfUnclaimed(email, reportDate, start));
    }

    private void sendReportIfUnclaimed(
            String email,
            LocalDate reportDate,
            LocalDateTime start
    ) {
        boolean dailyReportEnabled = notificationPreferenceService == null
                ? emailAlertService.isDailyReportEnabled(email)
                : notificationPreferenceService.isDailyReportEmailEnabled(email);
        if (!dailyReportEnabled) {
            return;
        }
        long successful = resultRepository
                .countByMonitoredApi_User_EmailAndIsSuccessAndCheckedAtAfter(
                        email,
                        1,
                        start
                );
        long failed = resultRepository
                .countByMonitoredApi_User_EmailAndIsSuccessAndCheckedAtAfter(
                        email,
                        0,
                        start
                );

        try {
            deliveryService.claim(email, reportDate);
        } catch (DataIntegrityViolationException alreadyClaimed) {
            return;
        }

        emailAlertService.sendDailyReport(email, successful, failed);
    }
}
