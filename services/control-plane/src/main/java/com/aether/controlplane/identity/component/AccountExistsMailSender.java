package com.aether.controlplane.identity.component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccountExistsMailSender {

    private final JavaMailSender mailSender;

    @Value("${aether.mail.from}")
    private String from;

    @Async
    public void send(String to) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject("You already have an Aether account");
        message.setText("Someone tried to sign up with this email. You already have an account: "
            + "sign in, or use \"Forgot password\" if you can't remember your password.\n\n"
            + "If this wasn't you, you can ignore this email.");
        try {
            mailSender.send(message);
        } catch (MailException e) {
            log.error("Failed to send account-exists email", e);
        }
    }
}
