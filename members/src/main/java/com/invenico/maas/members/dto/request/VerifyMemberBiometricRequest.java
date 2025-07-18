package com.invenico.maas.members.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class VerifyMemberBiometricRequest {

    @NotBlank(message = "Member number is required")
    private String memberNumber;

    @Valid
    @NotNull(message = "Biometric data is required")
    BiometricData minutiaeEnrolment;
}
