package com.invenico.maas.billing.dto.request;

import com.invenico.maas.billing.enums.PaymentMethodType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PayInvoiceExpressPaymentRequest {

    @NotNull(message = "Invoice should be provided")
    private Long invoiceId;

    @NotNull(message = "Payment method should be provided")
    private PaymentMethodType paymentMethod;

    @NotBlank(message = "Mobile number should be provided")
    private String paymentMobileNumber;
}
