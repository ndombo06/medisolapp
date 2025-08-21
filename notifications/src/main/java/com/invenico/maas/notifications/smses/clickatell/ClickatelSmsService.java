package com.invenico.maas.notifications.smses.clickatell;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClickatelSmsService {

    private final ClickatelFeignClient clickatelFeignClient;

    @Value("${sms.clickatell.api-key}")
    private String smsApiKey;

    public void sendSms(final String to, final String message) {
        log.info("Sending SMS to {} via clickatell", to);
        clickatelFeignClient.sendSms(smsApiKey, to, message);
        log.info("SMS sent successfully");
    }
}
