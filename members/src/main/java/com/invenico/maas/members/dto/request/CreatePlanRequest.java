package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.model.Benefit;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Set;

@Data
public class CreatePlanRequest {

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Plan name should be provided")
    private String name;

    @Valid
    @NotNull(message = "Rate should be provided")
    private Set<CreateRateRequest> rates;

    @Valid
    @NotNull(message = "Benefits should be provided")
    private Set<CreateBenefitRequest> benefits;

    @NotBlank(message = "Currency should be provided")
    private Currency currency;

    @NotNull(message = "Plan scheme should be provided")
    private Long planSchemeId;

}
