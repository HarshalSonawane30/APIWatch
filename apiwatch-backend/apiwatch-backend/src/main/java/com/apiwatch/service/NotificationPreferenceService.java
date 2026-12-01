package com.apiwatch.service;

import com.apiwatch.dto.NotificationPreferenceRequest;
import com.apiwatch.entity.UserNotificationPreference;
import com.apiwatch.repository.UserNotificationPreferenceRepository;
import com.apiwatch.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class NotificationPreferenceService {

    private final UserNotificationPreferenceRepository preferenceRepository;
    private final UserRepository userRepository;

    public NotificationPreferenceService(
            UserNotificationPreferenceRepository preferenceRepository,
            UserRepository userRepository
    ) {
        this.preferenceRepository = preferenceRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public boolean isFailureEmailEnabled(String email) {
        return preferenceRepository.findByUser_Email(normalizeEmail(email))
                .map(p -> Integer.valueOf(1).equals(p.getFailureEmail()))
                .orElse(true);
    }

    @Transactional(readOnly = true)
    public boolean isRecoveryEmailEnabled(String email) {
        return preferenceRepository.findByUser_Email(normalizeEmail(email))
                .map(p -> Integer.valueOf(1).equals(p.getRecoveryEmail()))
                .orElse(true);
    }

    @Transactional(readOnly = true)
    public boolean isDailyReportEmailEnabled(String email) {
        return preferenceRepository.findByUser_Email(normalizeEmail(email))
                .map(p -> Integer.valueOf(1).equals(p.getDailyReportEmail()))
                .orElse(true);
    }

    @Transactional
    public void updatePreferences(
            String email,
            NotificationPreferenceRequest request
    ) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        UserNotificationPreference preference = preferenceRepository
                .findByUser_Email(normalizedEmail)
                .orElseGet(() -> {
                    UserNotificationPreference newPreference =
                            new UserNotificationPreference();
                    newPreference.setUser(userRepository
                            .findByEmail(normalizedEmail)
                            .orElseThrow(() -> new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "User not found"
                            )));
                    return newPreference;
                });

        preference.setFailureEmail(request.getFailureEmail());
        preference.setRecoveryEmail(request.getRecoveryEmail());
        preference.setDailyReportEmail(request.getDailyReportEmail());
        preferenceRepository.save(preference);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
