package com.apiwatch.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

@Service
public class MonitoringRateLimitService {

    private static final int MAX_CHECKS_PER_WINDOW = 10;
    private static final long WINDOW_NANOS = 60_000_000_000L;

    private static final class UserLimit {
        private long windowStartNanos = System.nanoTime();
        private int count;
    }

    private final ConcurrentHashMap<String, UserLimit> limits =
            new ConcurrentHashMap<>();

    public boolean isAllowed(String email) {
        String key = email == null ? "" : email.trim().toLowerCase();
        UserLimit limit = limits.computeIfAbsent(key, ignored -> new UserLimit());

        synchronized (limit) {
            long now = System.nanoTime();
            if (now - limit.windowStartNanos >= WINDOW_NANOS) {
                limit.windowStartNanos = now;
                limit.count = 0;
            }

            if (limit.count >= MAX_CHECKS_PER_WINDOW) {
                return false;
            }

            limit.count++;
            return true;
        }
    }
}
