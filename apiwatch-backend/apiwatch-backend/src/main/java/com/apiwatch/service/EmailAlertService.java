package com.apiwatch.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class EmailAlertService {

    private final JavaMailSender mailSender;

    // Prevent repeated alerts for the same API
    private final Map<Long, Instant> lastAlertTimes =
            new ConcurrentHashMap<>();

    private static final long ALERT_COOLDOWN_MINUTES = 15;

    public EmailAlertService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendFailureAlert(
            Long apiId,
            String recipient,
            String apiName,
            String apiUrl,
            Integer httpStatus,
            String errorMessage
    ) {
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
}
