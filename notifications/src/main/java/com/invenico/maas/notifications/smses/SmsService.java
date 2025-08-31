package com.invenico.maas.notifications.smses;

import com.invenico.maas.commons.enums.Parameters;
import com.invenico.maas.commons.enums.SmsGatewayValues;
import com.invenico.maas.commons.jpa.SystemConfigsRepository;
import com.invenico.maas.notifications.smses.clickatell.ClickatelSmsService;
import com.invenico.maas.notifications.smses.infobip.InfobipSmsService;
import com.invenico.maas.notifications.smses.zb.ZbSmsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class SmsService {

    private final SystemConfigsRepository systemConfigsRepository;
    private final InfobipSmsService infobipSmsService;
    private final ClickatelSmsService clickatelSmsService;
    private final ZbSmsService zbSmsService;

    private static final SmsGatewayValues DEFAULT_GATEWAY = SmsGatewayValues.INFOBIP;

    @Async
    public void send(final String to, final String message) {
        try {
            final SmsGatewayValues gateway = systemConfigsRepository.findValueByParameter(Parameters.SMS_GATEWAY)
                    .map(SmsGatewayValues::valueOf)
                    .orElse(DEFAULT_GATEWAY);

            switch (gateway) {
                case INFOBIP -> infobipSmsService.sendSms(to, message);
                case ZB -> zbSmsService.sendSms(to, message);
                case CLICKATEL -> clickatelSmsService.sendSms(to, message);
                default -> log.warn("Unsupported SMS gateway: {}", gateway);
            }

            log.debug("SMS sent to {} via {} gateway", to, gateway);

        } catch (Exception e) {
            log.error("Error sending SMS to {}: {}", to, e.getMessage());
        }
    }
}
