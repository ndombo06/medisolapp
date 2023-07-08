package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.invenico.maas.members.enums.Currency;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdatePlanRequest {

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Plan name should be provided")
    private String name;

    @NotBlank(message = "Currency should be provided")
    private Currency currency;

    @NotNull(message = "Plan scheme should be provided")
    private Long planSchemeId;

}
