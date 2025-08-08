package com.invenico.maas.usermanager.events;

import com.invenico.maas.commons.PasswordGenerator;
import com.invenico.maas.notifications.emails.EmailFormatter;
import com.invenico.maas.notifications.emails.EmailNotifierTemplate;
import com.invenico.maas.notifications.emails.EmailService;
import com.invenico.maas.usermanager.repository.UserRepository;
import lombok.SneakyThrows;
import lombok.val;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import static com.invenico.maas.notifications.emails.EmailFormatter.bold;
import static com.invenico.maas.usermanager.model.SystemGroups.MEMBER;

@Component
public class OnAccountCreationEmailEventListener extends EmailNotifierTemplate implements ApplicationListener<OnAccountCreationEmailEvent> {

    private final PasswordEncoder passwordEncoder;

    private final UserRepository userRepository;

    protected OnAccountCreationEmailEventListener(EmailService emailService, PasswordEncoder passwordEncoder, UserRepository userRepository) {
        super(emailService);
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }

    @SneakyThrows
    @Override
    @Async
    public void onApplicationEvent(OnAccountCreationEmailEvent event) {
        val user = event.getUser();

        recipient.add(user.getEmail());

        emailFormatter = new EmailFormatter();

        subject = "Welcome to CBHI – Your Account Is Ready";

        name = user.getName();

        emailFormatter.addParagraph(
                String.format("Congratulations %s! Your CBHI account has been activated.", bold(name)));
        emailFormatter.addParagraph("Here are your account credentials:");
        emailFormatter.addParagraph(
                String.format("%s: %s", bold("Username"), user.getUsername()));

        if (user.isPasswordGenerated()) {
            val rawPassword = StringUtils.equals(MEMBER.name(), user.getGroup().getName()) ?
                    PasswordGenerator.generateMemberPassword() :
                    PasswordGenerator.generatePassword(8);

            val encryptedPassword = passwordEncoder.encode(rawPassword);
            user.setPassword(encryptedPassword);
            userRepository.save(user);

            emailFormatter.addParagraph(
                    String.format("%s: %s", bold("Temporary Password"), bold(rawPassword)));
            emailFormatter.addParagraph(
                    "For your security, please change this password after you log in.");

        } else {
            emailFormatter.addParagraph("Use the password you chose during registration to sign in.");
        }

        emailFormatter.addParagraph("To get started, click the link below to access your dashboard:");

        new Thread(this::sendEmail).start();
    }

}
