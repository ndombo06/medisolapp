package com.invenico.maas.billing.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ConfirmExpressPaymentRequest {

    @NotBlank(message = "Transaction reference is required")
    private String transactionReference;

    @NotBlank(message = "OTP should be provided")
    private String otp;

    @NotBlank(message = "Mobile number should be provided")
    private String paymentMobileNumber;
}
