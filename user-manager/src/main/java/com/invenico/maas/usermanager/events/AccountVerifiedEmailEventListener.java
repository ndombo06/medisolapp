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
public class AccountVerifiedEmailEventListener extends EmailNotifierTemplate implements ApplicationListener<AccountVerifiedEmailEvent> {

    /*
    @Value("${client-portal.url}")
    private String clientPortalLink;
*/
    private final PasswordEncoder passwordEncoder;

    private final UserRepository userRepository;

    protected AccountVerifiedEmailEventListener(EmailService emailService, PasswordEncoder passwordEncoder, UserRepository userRepository) {
        super(emailService);
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }

    @SneakyThrows
    @Override
    @Async
    public void onApplicationEvent(AccountVerifiedEmailEvent event) {

        val user = event.getUser();

        recipient.add(user.getEmail());

        emailFormatter = new EmailFormatter();

        subject = "Account verified successfully";

        name = user.getName();

        emailFormatter.addParagraph("Your account has been verified. ");
        emailFormatter.addParagraph(String.format("%s: %s", bold("username"), user.getUsername()));

        if (user.isPasswordGenerated()) {

            val rawPassword = StringUtils.equals(MEMBER.name(), user.getGroup().getName()) ?
                    PasswordGenerator.generateMemberPassword() :
                    PasswordGenerator.generatePassword(8);

            val encryptedPassword = passwordEncoder.encode(rawPassword);

            user.setPassword(encryptedPassword);

            userRepository.save(user);

            emailFormatter.addParagraph("Your Login Password is : ".concat(bold(rawPassword)));

            emailFormatter.addParagraph("You can change this password at any time, once you have logged in.");

        } else {
            emailFormatter.addParagraph("The password is the one used to create the account");
        }

        emailFormatter.addParagraph("You can use the link below to login to your account.");

//        if (user.getGroup().getName().equals(SystemGroups.CLIENT.name())) {
//            emailFormatter.addLink(clientPortalLink);
//        }


        new Thread(this::sendEmail).start();
    }

}
