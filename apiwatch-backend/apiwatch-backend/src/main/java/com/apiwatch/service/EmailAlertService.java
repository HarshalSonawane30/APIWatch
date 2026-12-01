package com.apiwatch.service;

import com.apiwatch.entity.UserNotificationPreference;
import com.apiwatch.repository.UserNotificationPreferenceRepository;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class EmailAlertService {

    private static final Logger logger =
            LoggerFactory.getLogger(EmailAlertService.class);

    private final JavaMailSender mailSender;
    private final UserNotificationPreferenceRepository preferenceRepository;

    // Prevent repeated alerts for the same API
    private final Map<Long, Instant> lastAlertTimes =
            new ConcurrentHashMap<>();

    private static final long ALERT_COOLDOWN_MINUTES = 15;

    public EmailAlertService(
            JavaMailSender mailSender,
            UserNotificationPreferenceRepository preferenceRepository
    ) {
        this.mailSender = mailSender;
        this.preferenceRepository = preferenceRepository;
    }

    public void sendFailureAlert(
            Long apiId,
            String recipient,
            String apiName,
            String apiUrl,
            Integer httpStatus,
            String errorMessage
    ) {
        if (!isEnabled(recipient, NotificationType.FAILURE)) {
            return;
        }
        Instant now = Instant.now();
        Instant lastAlert = lastAlertTimes.get(apiId);

        if (lastAlert != null && now.isBefore(lastAlert.plusSeconds(
                ALERT_COOLDOWN_MINUTES * 60
        ))) {
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(recipient);
        message.setSubject("APIWatch Alert: API Failure - " + apiName);
        message.setText(
                "Hello,\n\n" +
                "APIWatch detected a failure in your monitored API.\n\n" +
                "API Name: " + apiName + "\n" +
                "API URL: " + apiUrl + "\n" +
                "HTTP Status: " +
                (httpStatus == null ? "Unavailable" : httpStatus) + "\n" +
                "Error: " +
                (errorMessage == null ? "Unknown error" : errorMessage) +
                "\n\n" +
                "Please investigate this issue.\n\n" +
                "Regards,\nAPIWatch Monitoring System"
        );

        mailSender.send(message);
        lastAlertTimes.put(apiId, now);
    }

    public void sendRecoveryAlert(
            String recipient,
            String apiName,
            String apiUrl
    ) {
        if (!isEnabled(recipient, NotificationType.RECOVERY)) {
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(recipient);
            message.setSubject("API Recovered: " + apiName);
            message.setText(
                    "Good news!\n\n" +
                    "Your monitored API is responding successfully again.\n\n" +
                    "API: " + apiName + "\n" +
                    "URL: " + apiUrl
            );
            mailSender.send(message);
        } catch (Exception exception) {
            logger.error(
                    "Unable to send recovery alert for API '{}'",
                    apiName
            );
        }
    }

    public void sendDailyReport(
            String recipient,
            long successful,
            long failed
    ) {
        if (!isDailyReportEnabled(recipient)) {
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(recipient);
            message.setSubject("APIWatch - Daily Monitoring Report");
            message.setText(
                    "Your APIWatch daily report\n\n" +
                    "Successful checks: " + successful + "\n" +
                    "Failed checks: " + failed + "\n" +
                    "Total checks: " + (successful + failed)
            );
            mailSender.send(message);
        } catch (Exception exception) {
            logger.error("Unable to send daily monitoring report");
        }
    }

    public boolean isDailyReportEnabled(String recipient) {
        return isEnabled(recipient, NotificationType.DAILY_REPORT);
    }

    private boolean isEnabled(String email, NotificationType notificationType) {
        try {
            UserNotificationPreference preference = preferenceRepository
                    .findByUser_Email(email.trim().toLowerCase(java.util.Locale.ROOT))
                    .orElse(null);
            if (preference == null) {
                return true;
            }
            Integer value = switch (notificationType) {
                case FAILURE -> preference.getFailureEmail();
                case RECOVERY -> preference.getRecoveryEmail();
                case DAILY_REPORT -> preference.getDailyReportEmail();
            };
            return Integer.valueOf(1).equals(value);
        } catch (Exception exception) {
            logger.error("Unable to check notification preference");
            return false;
        }
    }

    private enum NotificationType {
        FAILURE,
        RECOVERY,
        DAILY_REPORT
    }
}
