package com.apiwatch.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UrlSecurityServiceTest {

    private final UrlSecurityService urlSecurityService =
            new UrlSecurityService();

    @Test
    void rejectsLoopbackAddress() {
        assertThrows(IllegalArgumentException.class,
                () -> urlSecurityService.validateUrl("http://127.0.0.1/health"));
    }

    @Test
    void rejectsCloudMetadataAddress() {
        assertThrows(IllegalArgumentException.class,
                () -> urlSecurityService.validateUrl("http://169.254.169.254/latest/meta-data/"));
    }

    @Test
    void rejectsMetadataHostname() {
        assertThrows(IllegalArgumentException.class,
                () -> urlSecurityService.validateUrl("http://metadata.google.internal/"));
    }

    @Test
    void allowsPublicHttpAddress() {
        assertDoesNotThrow(
                () -> urlSecurityService.validateUrl("https://1.1.1.1/dns-query")
        );
    }
}
