package com.aether.controlplane.common.crypto;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

@Component
@EnableConfigurationProperties(EncryptionProperties.class)
class AesGcmSecretCipherAdapter implements SecretCipherPort {

    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int KEY_LENGTH_BYTES = 32;
    private static final int INITIALIZATION_VECTOR_LENGTH_BYTES = 12;
    private static final int AUTHENTICATION_TAG_LENGTH_BITS = 128;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final SecretKey masterKey;

    AesGcmSecretCipherAdapter(EncryptionProperties encryptionProperties) {
        byte[] keyBytes = Base64.getDecoder().decode(encryptionProperties.masterKey());
        if (keyBytes.length != KEY_LENGTH_BYTES) {
            throw new IllegalStateException("Encryption master key must be 32 bytes, Base64 encoded.");
        }
        this.masterKey = new SecretKeySpec(keyBytes, "AES");
    }

    @Override
    public String encrypt(String plainText, String context) {
        byte[] initializationVector = new byte[INITIALIZATION_VECTOR_LENGTH_BYTES];
        SECURE_RANDOM.nextBytes(initializationVector);
        byte[] cipherText = transform(Cipher.ENCRYPT_MODE, initializationVector,
            plainText.getBytes(StandardCharsets.UTF_8), context);
        byte[] payload = ByteBuffer.allocate(initializationVector.length + cipherText.length)
            .put(initializationVector)
            .put(cipherText)
            .array();
        return Base64.getEncoder().encodeToString(payload);
    }

    @Override
    public String decrypt(String encryptedText, String context) {
        ByteBuffer payload = ByteBuffer.wrap(Base64.getDecoder().decode(encryptedText));
        byte[] initializationVector = new byte[INITIALIZATION_VECTOR_LENGTH_BYTES];
        payload.get(initializationVector);
        byte[] cipherText = new byte[payload.remaining()];
        payload.get(cipherText);
        byte[] plainBytes = transform(Cipher.DECRYPT_MODE, initializationVector, cipherText, context);
        return new String(plainBytes, StandardCharsets.UTF_8);
    }

    private byte[] transform(int cipherMode, byte[] initializationVector, byte[] input, String context) {
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(cipherMode, masterKey,
                new GCMParameterSpec(AUTHENTICATION_TAG_LENGTH_BITS, initializationVector));
            cipher.updateAAD(context.getBytes(StandardCharsets.UTF_8));
            return cipher.doFinal(input);
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Secret encryption operation failed", exception);
        }
    }
}
