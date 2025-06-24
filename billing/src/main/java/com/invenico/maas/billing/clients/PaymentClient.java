package com.invenico.maas.billing.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "paymentClient", url = "${payment-gateway.url}")
public interface PaymentClient {

    @PostMapping("/payments/initiate-transaction")
    PaymentGatewayResponse initiateTransaction(@RequestHeader("x-api-key") String apiKey,
                                               @RequestHeader("x-api-secret") String apiSecret,
                                               @RequestBody PaymentGatewayRequest paymentRequest);
}