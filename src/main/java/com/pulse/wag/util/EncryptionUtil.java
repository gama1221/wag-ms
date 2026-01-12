package com.pulse.wag.util;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Utility class for end-to-end encryption of messages.
 * Note: In production, use proper key exchange (e.g., Diffie-Hellman) and key management.
 * This is a simplified implementation for demonstration.
 */
public class EncryptionUtil {

    private static final String ALGORITHM = "AES";
    private static final int KEY_SIZE = 256;

    /**
     * Generate a secret key for encryption.
     * In production, this should be shared securely between users (e.g., via key exchange).
     */
    public static String generateKey() throws Exception {
        KeyGenerator keyGenerator = KeyGenerator.getInstance(ALGORITHM);
        keyGenerator.init(KEY_SIZE);
        SecretKey secretKey = keyGenerator.generateKey();
        return Base64.getEncoder().encodeToString(secretKey.getEncoded());
    }

    /**
     * Encrypt a message using AES encryption.
     */
    public static String encrypt(String message, String keyBase64) throws Exception {
        SecretKeySpec secretKey = new SecretKeySpec(
                Base64.getDecoder().decode(keyBase64), ALGORITHM);
        
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        
        byte[] encryptedBytes = cipher.doFinal(message.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    /**
     * Decrypt a message using AES decryption.
     */
    public static String decrypt(String encryptedMessage, String keyBase64) throws Exception {
        SecretKeySpec secretKey = new SecretKeySpec(
                Base64.getDecoder().decode(keyBase64), ALGORITHM);
        
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        
        byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedMessage));
        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }

    /**
     * Generate a shared secret key for a conversation.
     * In production, use proper key exchange protocol.
     */
    public static String generateSharedKey(String user1, String user2) {
        // Simple deterministic key generation (for demo purposes)
        // In production, use proper key exchange
        String combined = user1.compareTo(user2) < 0 ? user1 + user2 : user2 + user1;
        return Base64.getEncoder().encodeToString(
                combined.getBytes(StandardCharsets.UTF_8));
    }
}

