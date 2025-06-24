package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.members.enums.Currency;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class ClinicVisitRequest {

    @NotNull(message = "Member should be provided")
    private Long memberId;

    @NotNull(message = "Service provider should be provided")
    private Long serviceProviderId;

    @NotNull(message = "Visit date should be provided")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate visitDate;

    @NotNull(message = "Currency code is required")
    private Currency currencyCode;

    @Valid
    @NotNull(message = "services should be provided")
    private List<ServiceOfferedRequest> services;
}