package com.invenico.maas.usermanager.client;

import com.invenico.maas.usermanager.dto.infobip.InfobipSmsRequest;
import com.invenico.maas.usermanager.dto.infobip.InfobipSmsResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "infobip-sms", url = "${infobip.api.url:https://69v36d.api.infobip.com}")
public interface InfobipFeignClient {

    @PostMapping(value = "/sms/3/messages", 
                 consumes = MediaType.APPLICATION_JSON_VALUE,
                 produces = MediaType.APPLICATION_JSON_VALUE)
    InfobipSmsResponse sendSms(@RequestHeader("Authorization") String authorization,
                              @RequestBody InfobipSmsRequest request);
}