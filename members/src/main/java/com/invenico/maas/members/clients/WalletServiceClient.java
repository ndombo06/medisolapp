package com.invenico.maas.members.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "walletServiceClient", url = "${payment-gateway.url}")
public interface WalletServiceClient {

    @PostMapping("/accounts/api/v1/subscribers/create")
    void register(@RequestBody RegisterSubscriberReq request,
                  @RequestHeader("x-api-key") String apiKey);

}
