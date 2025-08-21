package com.invenico.maas.notifications.smses.zb;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "zbclient-sms", url = "${sms.zb.api-url}")
public interface ZbSmsClient {

    @PostMapping("/api/v1/sms")
    void sendSms(@RequestBody ZbSmsRequest request);
}
