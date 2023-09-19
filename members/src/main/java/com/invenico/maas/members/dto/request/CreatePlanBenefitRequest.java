package com.invenico.maas.members.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreatePlanBenefitRequest {

    @NotNull(message = "Plan should be provided")
    private Long planId;

    @NotNull(message = "Benefit should be provided")
    private Long benefitId;

    @NotNull(message = "Benefit limit should be provided")
    private BigDecimal benefitLimit;

    private boolean useGlobalLimit;
}
