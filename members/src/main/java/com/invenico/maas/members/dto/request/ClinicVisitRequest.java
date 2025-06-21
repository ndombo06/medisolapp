package com.invenico.maas.members.dto.request;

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
    private LocalDate visitDate;

    @Valid
    @NotNull(message = "services should be provided")
    private List<ServiceOfferedRequest> services;
}