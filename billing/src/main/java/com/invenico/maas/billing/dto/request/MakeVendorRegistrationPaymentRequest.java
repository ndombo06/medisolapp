package com.invenico.maas.billing.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.invenico.maas.billing.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MakeVendorRegistrationPaymentRequest {

    @JsonIgnore
    private String vendorId;

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

}
