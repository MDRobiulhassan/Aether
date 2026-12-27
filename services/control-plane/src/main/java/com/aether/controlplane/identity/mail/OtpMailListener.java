package com.aether.controlplane.identity.mail;

import com.aether.controlplane.common.mail.MailDispatcher;
import com.aether.controlplane.identity.enums.OtpPurpose;
import com.aether.controlplane.identity.event.OtpIssuedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class OtpMailListener {

    private final MailDispatcher mailDispatcher;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void sendOtpEmail(OtpIssuedEvent event) {
        mailDispatcher.send(event.email(), buildSubject(event.purpose()),
            buildBody(event.purpose(), event.code(), event.ttl()));
    }

    private String buildSubject(OtpPurpose purpose) {
        return switch (purpose) {
            case EMAIL_VERIFICATION -> "Verify your Aether email";
            case PASSWORD_RESET -> "Reset your Aether password";
        };
    }

    private String buildBody(OtpPurpose purpose, String code, Duration timeToLive) {
        String introduction = switch (purpose) {
            case EMAIL_VERIFICATION -> "Your Aether email verification code is:";
            case PASSWORD_RESET -> "Your Aether password reset code is:";
        };
        return introduction + "\n\n" + code + "\n\n"
            + "This code expires in " + timeToLive.toMinutes() + " minutes. "
            + "If you didn't request it, you can ignore this email.";
    }
}
