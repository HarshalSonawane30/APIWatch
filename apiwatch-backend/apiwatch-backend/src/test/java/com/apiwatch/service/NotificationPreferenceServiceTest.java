package com.apiwatch.service;

import com.apiwatch.dto.NotificationPreferenceRequest;
import com.apiwatch.entity.User;
import com.apiwatch.entity.UserNotificationPreference;
import com.apiwatch.repository.UserNotificationPreferenceRepository;
import com.apiwatch.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NotificationPreferenceServiceTest {

    @Test
    void createsPreferenceForAuthenticatedUserAndSavesSelections() {
        UserNotificationPreferenceRepository preferences =
                mock(UserNotificationPreferenceRepository.class);
        UserRepository users = mock(UserRepository.class);
        User user = new User();
        user.setEmail("owner@example.com");
        when(preferences.findByUser_Email("owner@example.com"))
                .thenReturn(Optional.empty());
        when(users.findByEmail("owner@example.com"))
                .thenReturn(Optional.of(user));
        when(preferences.save(any(UserNotificationPreference.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        NotificationPreferenceRequest request = new NotificationPreferenceRequest();
        request.setFailureEmail(0);
        request.setRecoveryEmail(1);
        request.setDailyReportEmail(0);

        new NotificationPreferenceService(preferences, users)
                .updatePreferences(" Owner@Example.com ", request);

        verify(preferences).save(org.mockito.ArgumentMatchers.argThat(saved ->
                saved.getUser() == user
                        && Integer.valueOf(0).equals(saved.getFailureEmail())
                        && Integer.valueOf(1).equals(saved.getRecoveryEmail())
                        && Integer.valueOf(0).equals(saved.getDailyReportEmail())
        ));
    }

    @Test
    void readsSavedNotificationPreferencesAndDefaultsToEnabled() {
        UserNotificationPreferenceRepository preferences =
                mock(UserNotificationPreferenceRepository.class);
        UserNotificationPreference saved = new UserNotificationPreference();
        saved.setFailureEmail(0);
        saved.setRecoveryEmail(1);
        saved.setDailyReportEmail(0);
        when(preferences.findByUser_Email("owner@example.com"))
                .thenReturn(Optional.of(saved));
        when(preferences.findByUser_Email("new@example.com"))
                .thenReturn(Optional.empty());
        NotificationPreferenceService service = new NotificationPreferenceService(
                preferences,
                mock(UserRepository.class)
        );

        assertEquals(false, service.isFailureEmailEnabled(" Owner@Example.com "));
        assertEquals(true, service.isRecoveryEmailEnabled("owner@example.com"));
        assertEquals(false, service.isDailyReportEmailEnabled("owner@example.com"));
        assertEquals(true, service.isFailureEmailEnabled("new@example.com"));
        assertEquals(true, service.isRecoveryEmailEnabled("new@example.com"));
        assertEquals(true, service.isDailyReportEmailEnabled("new@example.com"));
    }
}
