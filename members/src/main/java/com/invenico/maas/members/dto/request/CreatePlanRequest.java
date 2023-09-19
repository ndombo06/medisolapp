package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.invenico.maas.members.enums.Currency;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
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

    @NotNull(message = "Currency should be provided")
    private Currency currency;

    @NotNull(message = "Plan scheme should be provided")
    private Long planSchemeId;

    @NotNull(message = "Plan global limit should be provided")
    private BigDecimal globalLimit;

}
