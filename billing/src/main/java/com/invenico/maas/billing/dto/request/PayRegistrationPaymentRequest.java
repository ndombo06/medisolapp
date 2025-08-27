package com.invenico.maas.billing.dto.request;

import com.invenico.maas.billing.enums.PaymentType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class PayRegistrationPaymentRequest extends MakeRegistrationPaymentRequest {

    @NotNull(message = "Payment type is required")
    private PaymentType paymentType;
}
