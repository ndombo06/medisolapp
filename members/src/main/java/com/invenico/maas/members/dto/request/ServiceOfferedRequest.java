package com.invenico.maas.members.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ServiceOfferedRequest {

    @NotBlank(message = "Service name should be provided")
    private String serviceName;

    @NotBlank(message = "Description should be provided")
    private String description;

    @NotNull(message = "Cost should be provided")
    private BigDecimal cost;
}