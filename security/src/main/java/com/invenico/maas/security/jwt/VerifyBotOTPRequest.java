package com.invenico.maas.security.jwt;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VerifyBotOTPRequest {

    @NotBlank(message = "Mobile number is required")
    private String mobileNumber;

    @NotBlank(message = "OTP is required")
    private String otp;

}
