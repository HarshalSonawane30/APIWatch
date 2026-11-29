package com.apiwatch.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class EncryptionService {

    private static final int NONCE_LENGTH_BYTES = 12;
    private static final int TAG_LENGTH_BITS = 128;
    private static final String FORMAT_VERSION = "v1";

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.encryption.key:}")
    private String encodedKey;

    public String encrypt(String plainText) {
        if (plainText == null || plainText.isBlank()) {
            return null;
        }

        try {
            byte[] nonce = new byte[NONCE_LENGTH_BYTES];
            secureRandom.nextBytes(nonce);

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, getKey(),
                    new GCMParameterSpec(TAG_LENGTH_BITS, nonce));
            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

            // Keep the v1 storage format compatible with the earlier encryption service.
            return FORMAT_VERSION + ":" + Base64.getEncoder().encodeToString(nonce)
                    + ":" + Base64.getEncoder().encodeToString(encrypted);
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Credential encryption failed");
        }
    }

    public String decrypt(String encryptedText) {
        if (encryptedText == null || encryptedText.isBlank()) {
            return null;
        }

        try {
            String[] parts = encryptedText.split(":", -1);
            if (parts.length != 3 || !FORMAT_VERSION.equals(parts[0])) {
                throw new IllegalArgumentException("Unsupported credential format");
            }

            byte[] nonce = Base64.getDecoder().decode(parts[1]);
            byte[] encrypted = Base64.getDecoder().decode(parts[2]);
            if (nonce.length != NONCE_LENGTH_BYTES || encrypted.length < 16) {
                throw new IllegalArgumentException("Invalid encrypted credential");
            }

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, getKey(),
                    new GCMParameterSpec(TAG_LENGTH_BITS, nonce));
            return new String(cipher.doFinal(encrypted), StandardCharsets.UTF_8);
        } catch (Exception exception) {
            // Deliberately do not include ciphertext, keys, or provider details in errors.
            throw new IllegalStateException("Credential decryption failed");
        }
    }

    private SecretKeySpec getKey() {
        try {
            if (encodedKey == null || encodedKey.isBlank()) {
                throw new IllegalArgumentException("Missing encryption key");
            }
            byte[] key = Base64.getDecoder().decode(encodedKey.trim());
            if (key.length != 32) {
                throw new IllegalArgumentException("Invalid encryption key length");
            }
            return new SecretKeySpec(key, "AES");
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException(
                    "API credential encryption is not configured"
            );
        }
    }
}
