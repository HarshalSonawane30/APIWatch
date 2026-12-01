package com.apiwatch.controller;

import com.apiwatch.dto.NotificationPreferenceRequest;
import com.apiwatch.service.NotificationPreferenceService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notification-preferences")
public class NotificationPreferenceController {

    private final NotificationPreferenceService service;

    public NotificationPreferenceController(
            NotificationPreferenceService service
    ) {
        this.service = service;
    }

    @PutMapping
    public ResponseEntity<String> updatePreferences(
            @Valid @RequestBody NotificationPreferenceRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        service.updatePreferences(userDetails.getUsername(), request);
        return ResponseEntity.ok("Notification preferences updated");
    }
}
