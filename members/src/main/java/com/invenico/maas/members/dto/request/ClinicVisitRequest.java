package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ClinicVisitRequest {

    @NotNull(message = "Member should be provided")
    private String memberNumber;

    @NotNull(message = "Service provider should be provided")
    private Long serviceProviderId;

    @NotNull(message = "Visit date should be provided")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate visitDate;

    @NotBlank(message = "Reason should be provided")
    private String reason;

    @NotBlank(message = "Biometric verification id should be provided")
    private String authId;
}