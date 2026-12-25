package com.aether.controlplane.identity.mail;

import com.aether.controlplane.common.mail.MailDispatcher;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AccountExistsMailSender {

    private final MailDispatcher mail;

    @Async
    public void send(String to) {
        mail.send(to, "You already have an Aether account",
            "Someone tried to sign up with this email. You already have an account: "
                + "sign in, or use \"Forgot password\" if you can't remember your password.\n\n"
                + "If this wasn't you, you can ignore this email.");
    }
}
