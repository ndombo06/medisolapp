package com.invenico.maas.notifications.smses.zb;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ZbSmsService {

    private final ZbSmsClient zbSmsClient;

    public void sendSms(String to, String message) {
        final ZbSmsRequest zbSmsRequest = new ZbSmsRequest();
        zbSmsRequest.setDestination(to);
        zbSmsRequest.setMsg(message);

        log.info("Sending SMS to {} via Zb", to);
        zbSmsClient.sendSms(zbSmsRequest);
        log.info("SMS sent successfully.");
    }
}
