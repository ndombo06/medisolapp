package com.invenico.maas.usermanager.client;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "sms-clickatell", url = "${sms.url}")
public interface ClickatelFeignClient {

    @GetMapping
    Object sendSms(@RequestParam("apiKey") String apiKey,
                   @RequestParam("to") String to,
                   @RequestParam("content") String content);
}
