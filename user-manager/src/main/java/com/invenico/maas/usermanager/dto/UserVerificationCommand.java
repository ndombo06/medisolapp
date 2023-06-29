package com.invenico.maas.usermanager.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class UserVerificationCommand {
    @NotBlank(message = "OTP should be provided")
    private String otp;

    @NotBlank(message = "Username should be provided")
    private String username;
}
