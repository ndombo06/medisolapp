package com.invenico.maas.usermanager.events;

import static com.invenico.maas.notifications.emails.EmailFormatter.bold;

import com.invenico.maas.notifications.emails.EmailFormatter;
import com.invenico.maas.notifications.emails.EmailNotifierTemplate;
import com.invenico.maas.notifications.emails.EmailService;
import lombok.val;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Component
public class ForgotPasswordEventListener extends EmailNotifierTemplate implements ApplicationListener<ForgotPasswordEvent> {

    @Value("${admin-portal.url}")
    private String adminPortalUrl;

    protected ForgotPasswordEventListener(EmailService emailService) {
        super(emailService);
    }

    @Override
    public void onApplicationEvent(ForgotPasswordEvent event) {

        val token = event.getToken();

        val user = token.getUser();

        subject = "Forgot password token";

        emailFormatter = new EmailFormatter();

        recipient.add(user.getEmail());

        name = user.getName();

        emailFormatter = new EmailFormatter();

        emailFormatter.addGreeting(bold("Hi ") + user.getName());

        emailFormatter.addParagraph("Your password reset token is: ");

        emailFormatter.addParagraph(token.getToken());

        emailFormatter.addParagraph(String.format("Token is valid until: %s", bold(token.getExpiryDate().toString())));

        emailFormatter.addParagraph("Please follow the link below to be directed to the password reset page: ");

        emailFormatter.addLink(adminPortalUrl + "/forgot-password?token=" + token.getToken());
        new Thread(this::sendEmail).start();

    }
}
