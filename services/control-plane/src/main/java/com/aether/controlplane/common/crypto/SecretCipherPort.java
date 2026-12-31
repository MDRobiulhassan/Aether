package com.aether.controlplane.common.crypto;

public interface SecretCipherPort {

    String encrypt(String plainText, String context);

    String decrypt(String encryptedText, String context);
}
