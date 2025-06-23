package com.invenico.maas.usermanager.events;

import com.invenico.maas.notifications.emails.EmailFormatter;
import com.invenico.maas.notifications.emails.EmailNotifierTemplate;
import com.invenico.maas.notifications.emails.EmailService;
import lombok.SneakyThrows;
import lombok.val;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class AccountVerificationEmailEventListener extends
        EmailNotifierTemplate implements ApplicationListener<AccountVerificationEmailEvent> {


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

        emailFormatter = new EmailFormatter();

        subject = "Verify your email address";

        emailFormatter.addGreeting("Hi " + user.getName());

        emailFormatter.addParagraph("Almost there...");

        emailFormatter.addParagraph("Token: " + otp.getToken());

        emailFormatter.addParagraph("By confirming your account, all future notifications will be sent to this email address.");

        new Thread(this::sendEmail).start();
    }

}
