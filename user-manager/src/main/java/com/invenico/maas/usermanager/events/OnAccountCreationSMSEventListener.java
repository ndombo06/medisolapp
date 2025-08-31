package com.invenico.maas.usermanager.events;

import com.invenico.maas.notifications.smses.SmsService;
import com.invenico.maas.notifications.smses.clickatell.ClickatelFeignClient;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OnAccountCreationSMSEventListener implements ApplicationListener<OnAccountCreationSmsEvent> {

    private final ClickatelFeignClient clickatelFeignClient;

    private final SmsService smsService;

    @SneakyThrows
    @Override
    @Async
    public void onApplicationEvent(OnAccountCreationSmsEvent event) {

        final String mobileNumber = event.getMobileNumber();
        log.info("---> Sending sms to {}", mobileNumber);

        if (StringUtils.isBlank(mobileNumber)) {
            log.warn("--->Could not send credentials for dependent {}. Phone number is not available",
                    event.getUsername());
            return;
        }

        final String message = "Your CHEF account has been activated. Here are your account credentials. " +
                "Username " + event.getUsername() + " Password " + event.getPassword() +
                ". For your security, please change this password after you log in.";

        smsService.send(mobileNumber, message);

        log.info("---> Sent sms to {} member number {}", mobileNumber, event.getUsername());
    }
}
