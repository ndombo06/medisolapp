package com.invenico.maas.billing.clients;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentGatewayRequest {
    private String orderReference;
    private BigDecimal amount;
    private String returnUrl;
    private String resultUrl;
    private String itemName;
    private String itemDescription;
    private String currencyCode;
    private String firstName;
    private String lastName;
    private String mobilePhoneNumber;
    private String email;
    private String cancelUrl;
    private String failureUrl;
}