package com.invenico.maas.notifications.smses.clickatell;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "clickatell-sms", url = "${sms.clickatell.api-url}")
public interface ClickatelFeignClient {

    @GetMapping("/messages/http/send")
    Object sendSms(@RequestParam("apiKey") String apiKey,
                   @RequestParam("to") String to,
                   @RequestParam("content") String content);
}
