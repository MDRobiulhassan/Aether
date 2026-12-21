package com.aether.controlplane.identity.component;

import com.aether.controlplane.identity.enums.OtpPurpose;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Slf4j
@Component
@RequiredArgsConstructor
public class OtpMailSender {

    private final JavaMailSender mailSender;

    @Value("${aether.mail.from}")
    private String from;

    @Async
    public void send(String to, OtpPurpose purpose, String code, Duration ttl) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject(purpose));
        message.setText(body(purpose, code, ttl));
        try {
            mailSender.send(message);
        } catch (MailException e) {
            log.error("Failed to send {} email", purpose, e);
        }
    }

    private String subject(OtpPurpose purpose) {
        return switch (purpose) {
            case EMAIL_VERIFICATION -> "Verify your Aether email";
            case PASSWORD_RESET -> "Reset your Aether password";
        };
    }

    private String body(OtpPurpose purpose, String code, Duration ttl) {
        String intro = switch (purpose) {
            case EMAIL_VERIFICATION -> "Your Aether email verification code is:";
            case PASSWORD_RESET -> "Your Aether password reset code is:";
        };
        return intro + "\n\n" + code + "\n\n"
            + "This code expires in " + ttl.toMinutes() + " minutes. "
            + "If you didn't request it, you can ignore this email.";
    }
}
