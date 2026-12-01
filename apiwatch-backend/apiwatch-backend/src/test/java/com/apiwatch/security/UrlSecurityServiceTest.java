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
    void rejectsCarrierGradeNatAddress() {
        assertThrows(IllegalArgumentException.class,
                () -> urlSecurityService.validateUrl("http://100.64.0.1/"));
    }

    @Test
    void rejectsUniqueLocalIpv6Address() {
        assertThrows(IllegalArgumentException.class,
                () -> urlSecurityService.validateUrl("http://[fc00::1]/"));
    }

    @Test
    void rejectsUnsupportedSchemeAndUrlCredentials() {
        assertThrows(IllegalArgumentException.class,
                () -> urlSecurityService.validateUrl("file:///etc/passwd"));
        assertThrows(IllegalArgumentException.class,
                () -> urlSecurityService.validateUrl("https://user:pass@1.1.1.1/"));
    }

    @Test
    void rejectsUnapprovedPorts() {
        assertThrows(IllegalArgumentException.class,
                () -> urlSecurityService.validateUrl("https://1.1.1.1:8443/"));
    }

    @Test
    void allowsPublicHttpAddress() {
        assertDoesNotThrow(
                () -> urlSecurityService.validateUrl("https://1.1.1.1/dns-query")
        );
    }
}
