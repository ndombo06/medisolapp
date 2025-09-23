package com.invenico.maas.billing.dto.request;

import com.invenico.maas.billing.enums.PaymentMethodType;
import com.invenico.maas.members.enums.PaymentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PayRegistrationExpressPaymentRequest {
    @NotNull(message = "Member is should be provided")
    private Long memberId;

    @NotNull(message = "Payment method should be provided")
    private PaymentMethodType paymentMethod;

    @NotBlank(message = "Mobile number should be provided")
    private String paymentMobileNumber;

    @NotNull(message = "Payment type is required")
    private PaymentType paymentType;
}
