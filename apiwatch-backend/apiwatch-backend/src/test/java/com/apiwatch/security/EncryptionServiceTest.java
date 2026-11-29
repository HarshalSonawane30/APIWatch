package com.apiwatch.security;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EncryptionServiceTest {

    private EncryptionService serviceWithTestKey() {
        EncryptionService service = new EncryptionService();
        byte[] key = new byte[32];
        for (int index = 0; index < key.length; index++) {
            key[index] = (byte) (index + 1);
        }
        ReflectionTestUtils.setField(
                service,
                "encodedKey",
                Base64.getEncoder().encodeToString(key)
        );
        return service;
    }

    @Test
    void encryptsAndDecryptsSecretWithoutStoringPlaintext() {
        EncryptionService encryptionService = serviceWithTestKey();
        String secret = "temporary-test-token";

        String encrypted = encryptionService.encrypt(secret);

        assertNotEquals(secret, encrypted);
        assertTrue(encrypted.startsWith("v1:"));
        assertEquals(secret, encryptionService.decrypt(encrypted));
    }

    @Test
    void rejectsTamperedCiphertext() {
        EncryptionService encryptionService = serviceWithTestKey();
        String encrypted = encryptionService.encrypt("temporary-test-token");
        String[] parts = encrypted.split(":");
        parts[2] = parts[2].substring(0, parts[2].length() - 2) + "AA";

        assertThrows(IllegalStateException.class,
                () -> encryptionService.decrypt(String.join(":", parts)));
    }
}
