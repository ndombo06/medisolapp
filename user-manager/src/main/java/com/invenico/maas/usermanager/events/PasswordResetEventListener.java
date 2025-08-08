package com.invenico.maas.usermanager.events;

import com.invenico.maas.notifications.emails.EmailFormatter;
import com.invenico.maas.notifications.emails.EmailNotifierTemplate;
import com.invenico.maas.notifications.emails.EmailService;
import lombok.val;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class PasswordResetEventListener extends EmailNotifierTemplate implements ApplicationListener<PasswordResetEvent> {

    protected PasswordResetEventListener(EmailService emailService) {
        super(emailService);
    }

    @Override
    @Async
    public void onApplicationEvent(PasswordResetEvent passwordResetEvent) {

        val user = passwordResetEvent.getUser();

        subject = "Password was reset successfully";

        emailFormatter = new EmailFormatter();

        recipient.add(user.getEmail());

        name = user.getName();

        emailFormatter = new EmailFormatter();

        emailFormatter.addGreeting(EmailFormatter.bold("Hi ") + user.getName());

        emailFormatter.addParagraph("Your account password has been successfully reset." +
                " The new password that you use to sign in is as follows:");

        emailFormatter.addParagraph(EmailFormatter.bold("Password: ") + passwordResetEvent.getRawPassword());

        emailFormatter.addParagraph("Please follow the link below to be directed to the login page.");

        emailFormatter.addLink("");

        emailFormatter.addParagraph("You can change the password to one that you can easily remember " +
                "when you login");

        new Thread(this::sendEmail).start();

    }

}
