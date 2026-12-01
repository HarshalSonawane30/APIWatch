package com.apiwatch.service;

import com.apiwatch.entity.UserNotificationPreference;
import com.apiwatch.repository.UserNotificationPreferenceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EmailAlertPreferenceTest {

    @Test
    void skipsFailureEmailWhenUserHasDisabledIt() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        UserNotificationPreferenceRepository preferences =
                mock(UserNotificationPreferenceRepository.class);
        UserNotificationPreference preference = new UserNotificationPreference();
        preference.setFailureEmail(0);
        when(preferences.findByUser_Email("owner@example.com"))
                .thenReturn(Optional.of(preference));

        new EmailAlertService(mailSender, preferences).sendFailureAlert(
                1L,
                "owner@example.com",
                "Payments",
                "https://example.com",
                500,
                "Failure"
        );

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void skipsRecoveryEmailWhenUserHasDisabledIt() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        UserNotificationPreferenceRepository preferences =
                mock(UserNotificationPreferenceRepository.class);
        UserNotificationPreference preference = new UserNotificationPreference();
        preference.setRecoveryEmail(0);
        when(preferences.findByUser_Email("owner@example.com"))
                .thenReturn(Optional.of(preference));

        new EmailAlertService(mailSender, preferences).sendRecoveryAlert(
                "owner@example.com",
                "Payments",
                "https://example.com"
        );

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void skipsDailyEmailWhenUserHasDisabledIt() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        UserNotificationPreferenceRepository preferences =
                mock(UserNotificationPreferenceRepository.class);
        UserNotificationPreference preference = new UserNotificationPreference();
        preference.setDailyReportEmail(0);
        when(preferences.findByUser_Email("owner@example.com"))
                .thenReturn(Optional.of(preference));

        new EmailAlertService(mailSender, preferences)
                .sendDailyReport("owner@example.com", 8, 2);

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }
}
