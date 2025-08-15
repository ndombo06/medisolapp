package com.invenico.maas.usermanager.events;

import com.invenico.maas.notifications.emails.EmailFormatter;
import com.invenico.maas.notifications.emails.EmailNotifierTemplate;
import com.invenico.maas.notifications.emails.EmailService;
import com.invenico.maas.usermanager.model.User;
import com.invenico.maas.usermanager.service.TokenService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OnCreateUserListener extends EmailNotifierTemplate implements ApplicationListener<OnUserCreateEvent> {

    private final TokenService tokenService;

    @Value("${admin-portal.url}")
    private String adminPortalUrl;

    public OnCreateUserListener(EmailService emailService, TokenService tokenService) {
        super(emailService);
        this.tokenService = tokenService;
    }

    @Override
    public void onApplicationEvent(OnUserCreateEvent onUserCreateEvent) {

        User user = onUserCreateEvent.getUser();

        val token = tokenService.getTokenByUser(user, 8);

        log.info("----->User token {}", token);

        emailFormatter = new EmailFormatter();

        subject = "New Account Successfully created";

        recipient.add(user.getEmail());

        name = user.getName();

        emailFormatter = new EmailFormatter();

        emailFormatter.addGreeting(EmailFormatter.bold("Hi ") + user.getName());

        emailFormatter.addParagraph("This email notifies you that a new account has been created for you with the " +
                "following login details.");

        emailFormatter.addParagraph(EmailFormatter.bold("Username: ") + user.getUsername());

        emailFormatter.addParagraph(EmailFormatter.bold("Password: ") + onUserCreateEvent.getPassword());

        emailFormatter.addParagraph("Please follow the link below to be directed to the login page: ");

        emailFormatter.addLink(adminPortalUrl);

        new Thread(this::sendEmail).start();

    }
}
