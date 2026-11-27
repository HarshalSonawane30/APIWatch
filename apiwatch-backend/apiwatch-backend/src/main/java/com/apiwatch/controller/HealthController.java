
package com.apiwatch.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/api/health")
    public Map<String, String> checkHealth() {

        return Map.of(
                "application", "APIWatch",
                "status", "UP",
                "message", "Backend is running successfully"
        );
    }
}
