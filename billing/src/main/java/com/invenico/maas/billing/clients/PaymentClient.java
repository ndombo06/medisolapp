package com.invenico.maas.billing.clients;

import com.invenico.maas.billing.dto.response.PaymentStatusResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "paymentClient", url = "${payment-gateway.url}/payments-gateway")
public interface PaymentClient {

    @PostMapping("/payments/initiate-transaction")
    PaymentGatewayResponse initiateTransaction(@RequestHeader("x-api-key") String apiKey,
                                               @RequestHeader("x-api-secret") String apiSecret,
                                               @RequestBody PaymentGatewayRequest paymentRequest);

    @GetMapping("/payments/transaction/{orderReference}/status/check")
    PaymentStatusResponse checkStatus(@PathVariable String orderReference);
}