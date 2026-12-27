package com.aether.controlplane.organization.mail;

import com.aether.controlplane.common.mail.MailDispatcher;
import com.aether.controlplane.organization.event.InvitationCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class InvitationMailListener {

    private final MailDispatcher mailDispatcher;

    @Value("${aether.frontend-url}")
    private String frontendUrl;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void sendInvitationEmail(InvitationCreatedEvent event) {
        String invitationLink = frontendUrl + "/invitations/accept?token=" + event.token();
        mailDispatcher.send(event.email(), "You're invited to an Aether organization",
            "You have been invited to join \"" + event.organizationName() + "\" on Aether.\n\n"
                + invitationLink + "\n\n"
                + "Sign in with this email address to accept. The link expires in "
                + event.ttl().toDays() + " days.");
    }
}
