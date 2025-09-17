package com.invenico.maas.billing.dto.request;

public class ConfirmExpressPaymentRequest {
    private String transactionReference;
    private String otp;
    private String paymentMobileNumber;
}
