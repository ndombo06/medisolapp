package com.invenico.maas.billing.clients;

import lombok.Data;

@Data
public class PaymentGatewayResponse {
    private String responseMessage;
    private String responseCode;
    private String transactionReference;
    private String paymentUrl;
    private String innbucksPaymentCode;
    private String status;
}
