package com.invenico.maas.billing.clients;

import com.invenico.maas.billing.dto.response.PaymentStatusResponse;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "paymentClient", url = "${payment-gateway.url}/payments-gateway")
public interface PaymentClient {

    @PostMapping("/payments/initiate-transaction")
    PaymentGatewayResponse initiateTransaction(@RequestHeader("x-api-key") String apiKey,
                                               @RequestHeader("x-api-secret") String apiSecret,
                                               @RequestBody @Valid PaymentGatewayRequest paymentRequest);

    @GetMapping("/payments/transaction/{orderReference}/status/check")
    PaymentStatusResponse checkStatus(@PathVariable String orderReference);

    @PostMapping(
            value = "/payments/express-checkout/innbucks",
            consumes = "application/json",
            produces = "application/json"
    )
    PaymentGatewayResponse initiateExpressCheckout(@RequestHeader("x-api-key") String apiKey,
                                                   @RequestHeader("x-api-secret") String apiSecret,
                                                   @RequestBody @Valid InnbucksCheckoutRequest request);

    @PostMapping(
            value = "/payments/express-checkout/ecocash",
            consumes = "application/json",
            produces = "application/json"
    )
    PaymentGatewayResponse initiateExpressCheckout(@RequestHeader("x-api-key") String apiKey,
                                                   @RequestHeader("x-api-secret") String apiSecret,
                                                   @RequestBody @Valid EcocashCheckoutRequest request);

    @PostMapping(
            value = "/payments/express-checkout/omari",
            consumes = "application/json",
            produces = "application/json"
    )
    PaymentGatewayResponse initiateExpressCheckout(@RequestHeader("x-api-key") String apiKey,
                                                   @RequestHeader("x-api-secret") String apiSecret,
                                                   @RequestBody @Valid OmariCheckoutRequest request);

    @PostMapping(
            value = "/payments/express-checkout/omari/confirmation",
            consumes = "application/json",
            produces = "application/json"
    )
    PaymentGatewayResponse confirmPayment(@RequestHeader("x-api-key") String apiKey,
                                          @RequestHeader("x-api-secret") String apiSecret,
                                          @RequestBody @Valid OmariConfirmPaymentRequest request);

    @PostMapping(
            value = "//payments/express-checkout/zb-payment",
            consumes = "application/json",
            produces = "application/json"
    )
    PaymentGatewayResponse initiateExpressCheckout(@RequestHeader("x-api-key") String apiKey,
                                                   @RequestHeader("x-api-secret") String apiSecret,
                                                   @RequestBody @Valid SmileCashCheckoutRequest request);

    @PostMapping(
            value = "/payments/express-checkout/zb-payment/confirmation",
            consumes = "application/json",
            produces = "application/json"
    )
    PaymentGatewayResponse confirmZbPayment(@RequestHeader("x-api-key") String apiKey,
                                            @RequestHeader("x-api-secret") String apiSecret,
                                            @RequestBody @Valid SmileCashConfirmPaymentRequest request);

}