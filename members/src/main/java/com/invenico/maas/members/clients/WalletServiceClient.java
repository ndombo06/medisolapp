package com.invenico.maas.members.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "walletServiceClient", url = "${payment-gateway.url}")
public interface WalletServiceClient {

    void register(@RequestBody RegisterSubscriberReq request);

}
