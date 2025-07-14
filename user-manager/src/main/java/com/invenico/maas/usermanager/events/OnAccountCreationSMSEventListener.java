package com.invenico.maas.usermanager.events;

import com.invenico.maas.commons.PasswordGenerator;
import com.invenico.maas.usermanager.client.ClickatelFeignClient;
import com.invenico.maas.usermanager.model.User;
import com.invenico.maas.usermanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.val;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import static com.invenico.maas.usermanager.model.SystemGroups.MEMBER;

@Component
@RequiredArgsConstructor
public class OnAccountCreationSMSEventListener implements ApplicationListener<OnAccountCreationSmsEvent> {

    private final PasswordEncoder passwordEncoder;

    private final UserRepository userRepository;

    private final ClickatelFeignClient clickatelFeignClient;

    @Value("${sms.api-key}")
    private String smsApiKey;

    @SneakyThrows
    @Override
    @Async
    public void onApplicationEvent(OnAccountCreationSmsEvent event) {
        final User user = event.getUser();

        final String mobileNumber = event.getMobileNumber();

        val rawPassword = StringUtils.equals(MEMBER.name(), user.getGroup().getName()) ?
                PasswordGenerator.generateMemberPassword() :
                PasswordGenerator.generatePassword(8);

        val encryptedPassword = passwordEncoder.encode(rawPassword);
        user.setPassword(encryptedPassword);
        userRepository.save(user);

        final String message = "Your CBHI account has been activated. Here are your account credentials. " +
                "Username:" + user.getUsername() + " Password:" + rawPassword +
                ". For your security, please change this password after you log in.";

        clickatelFeignClient.sendSms(smsApiKey, mobileNumber, message);
    }
}
