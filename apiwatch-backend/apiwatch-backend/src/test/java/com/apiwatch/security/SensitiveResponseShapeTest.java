package com.apiwatch.security;

import com.apiwatch.dto.MonitoredApiResponse;
import com.apiwatch.dto.UserResponse;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;

class SensitiveResponseShapeTest {

    @Test
    void publicResponseDtosDoNotExposeCredentialsOrPasswordHashes() {
        Set<String> monitoredApiFields = Stream.of(
                        MonitoredApiResponse.class.getDeclaredFields())
                .map(field -> field.getName().toLowerCase())
                .collect(Collectors.toSet());
        Set<String> userFields = Stream.of(UserResponse.class.getDeclaredFields())
                .map(field -> field.getName().toLowerCase())
                .collect(Collectors.toSet());

        assertFalse(monitoredApiFields.contains("authsecret"));
        assertFalse(monitoredApiFields.contains("requestheaders"));
        assertFalse(monitoredApiFields.contains("requestbody"));
        assertFalse(userFields.contains("passwordhash"));
        assertFalse(userFields.contains("password"));
    }
}
