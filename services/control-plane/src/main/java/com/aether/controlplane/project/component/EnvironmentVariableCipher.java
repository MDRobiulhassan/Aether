package com.aether.controlplane.project.component;

import com.aether.controlplane.common.crypto.SecretCipherPort;
import com.aether.controlplane.project.entity.EnvironmentVariable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EnvironmentVariableCipher {

    private final SecretCipherPort secretCipherPort;

    public void encryptInto(EnvironmentVariable variable, String plainValue) {
        variable.setEncryptedValue(secretCipherPort.encrypt(plainValue, buildContext(variable)));
    }

    public String decrypt(EnvironmentVariable variable) {
        return secretCipherPort.decrypt(variable.getEncryptedValue(), buildContext(variable));
    }

    private String buildContext(EnvironmentVariable variable) {
        return variable.getEnvironment().getId() + ":" + variable.getName();
    }
}
