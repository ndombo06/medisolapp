package com.invenico.maas.usermanager.events;

import com.invenico.maas.notifications.emails.EmailNotifierTemplate;
import com.invenico.maas.notifications.emails.EmailService;
import com.invenico.maas.usermanager.model.SystemGroups;
import lombok.SneakyThrows;
import lombok.val;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class AccountVerificationEmailEventListener extends
        EmailNotifierTemplate implements ApplicationListener<AccountVerificationEmailEvent> {

/*
    @Value("${client-portal.url}")
    private String clientPortalLink;
*/
    @Value("${admin-portal.url}")
    private String adminPortalLink;

    protected AccountVerificationEmailEventListener(EmailService emailService) {
        super(emailService);
    }

    @SneakyThrows
    @Override
    @Async
    public void onApplicationEvent(AccountVerificationEmailEvent event) {

        val user = event.getUser();

        val otp = event.getToken();

        recipient.add(user.getEmail());

        subject = "Verify your email address";

        emailFormatter.addGreeting("Hi " + user.getName());

        emailFormatter.addParagraph("Almost there...");

        String verificationUrl = String.format("auth/verify-user?otp=%s&username=%s", otp.getToken(),
                user.getUsername());

        if (user.getGroup().getName().equals(SystemGroups.ADMIN.name())) {
            verificationUrl = String.format("%s%s", adminPortalLink, verificationUrl);
        }

        emailFormatter.addLink(verificationUrl);

        emailFormatter.addParagraph("By confirming your account, all future notifications will be sent to this email address.");

        new Thread(this::sendEmail).start();
    }

}
