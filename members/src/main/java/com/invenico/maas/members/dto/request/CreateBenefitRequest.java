package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateBenefitRequest {

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Benefit name should be provided")
    private String name;

    @DecimalMin("0.0")
    private BigDecimal benefitLimit = BigDecimal.ZERO;

    private boolean preAuthRequired = false;

    @JsonIgnore
    private long planId;
}
