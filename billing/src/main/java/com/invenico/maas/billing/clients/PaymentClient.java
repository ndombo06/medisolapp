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

    @PostMapping(
            value = "/payments/express-checkout/innbucks",
            consumes = "application/json",
            produces = "application/json"
    )
    PaymentGatewayResponse initiateExpressCheckout(@RequestBody InnbucksCheckoutRequest request);

    @PostMapping(
            value = "/payments/express-checkout/ecocash",
            consumes = "application/json",
            produces = "application/json"
    )
    PaymentGatewayResponse initiateExpressCheckout(@RequestBody EcocashCheckoutRequest request);

    @PostMapping(
            value = "/payments/express-checkout/omari",
            consumes = "application/json",
            produces = "application/json"
    )
    PaymentGatewayResponse initiateExpressCheckout(@RequestBody OmariCheckoutRequest request);

    @PostMapping(
            value = "/payments/express-checkout/omari/confirmation",
            consumes = "application/json",
            produces = "application/json"
    )
    PaymentGatewayResponse confirmPayment(@RequestBody OmariConfirmPaymentRequest request);

    @PostMapping(
            value = "//payments/express-checkout/zb-payment",
            consumes = "application/json",
            produces = "application/json"
    )
    PaymentGatewayResponse initiateExpressCheckout(@RequestBody SmileCashCheckoutRequest request);

    @PostMapping(
            value = "/payments/express-checkout/zb-payment/confirmation",
            consumes = "application/json",
            produces = "application/json"
    )
    PaymentGatewayResponse confirmZbPayment(@RequestBody SmileCashConfirmPaymentRequest request);

}