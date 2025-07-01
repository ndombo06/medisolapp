package com.invenico.maas.billing.dto.response;


import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@ToString
@Data
public class PaymentStatusResponse {
    private String merchantId;
    private String reference;
    private String orderReference;
    private String itemName;
    private BigDecimal amount;
    private String currency;
    private String paymentOption;
    private String status;
    private LocalDateTime createdDate;
    private String returnUrl;
    private String resultUrl;
    private BigDecimal clientFee;
    private BigDecimal merchantFee;
}
