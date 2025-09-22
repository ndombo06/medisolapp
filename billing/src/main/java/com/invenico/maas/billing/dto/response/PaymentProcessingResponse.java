package com.invenico.maas.billing.dto.response;

import com.invenico.maas.billing.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentProcessingResponse {
    private String gatewayTransactionReference;
    private String paymentUrl;
    private PaymentStatus paymentStatus;
    private String transactionReference;
    private String message;
}
