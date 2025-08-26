package com.invenico.maas.usermanager.events;

import com.invenico.maas.notifications.emails.EmailFormatter;
import com.invenico.maas.notifications.emails.EmailNotifierTemplate;
import com.invenico.maas.notifications.emails.EmailService;
import lombok.SneakyThrows;
import lombok.val;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import static com.invenico.maas.notifications.emails.EmailFormatter.bold;

@Component
public class OnAccountCreationEmailEventListener extends EmailNotifierTemplate
        implements ApplicationListener<OnAccountCreationEmailEvent> {

    protected OnAccountCreationEmailEventListener(EmailService emailService) {
        super(emailService);
    }

    @SneakyThrows
    @Override
    @Async
    public void onApplicationEvent(OnAccountCreationEmailEvent event) {
        val user = event.getUser();

        recipient.add(user.getEmail());

        emailFormatter = new EmailFormatter();

        subject = "Welcome to CHEF – Your Account Is Ready";

        name = user.getName();

        emailFormatter.addParagraph(
                String.format("Congratulations %s! Your CHEF account has been activated.", bold(name)));
        emailFormatter.addParagraph("Here are your account credentials:");
        emailFormatter.addParagraph(
                String.format("%s: %s", bold("Username"), user.getUsername()));

        if (user.isPasswordGenerated()) {

            emailFormatter.addParagraph(
                    String.format("%s: %s", bold("Temporary Password"), bold(event.getClearPassword())));
            emailFormatter.addParagraph(
                    "For your security, please change this password after you log in.");

        } else {
            emailFormatter.addParagraph("Use the password you chose during registration to sign in.");
        }

        emailFormatter.addParagraph("To get started, click the link below to access your dashboard:");

        new Thread(this::sendEmail).start();
    }

}
