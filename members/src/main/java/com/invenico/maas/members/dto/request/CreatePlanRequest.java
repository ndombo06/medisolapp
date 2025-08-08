package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.enums.BillingCycle;
import com.invenico.maas.members.enums.PlanType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreatePlanRequest {

    @JsonIgnore
    private Long id;

    @NotNull(message = "Plan name should be provided")
    private PlanType name;

    @NotNull(message = "Currency should be provided")
    private Currency currency;

    @NotNull(message = "Price should be provided")
    private BigDecimal price;

    private int visitLimit = 6;

    @NotNull(message = "Billy cycle should be provided")
    private BillingCycle billingCycle;

}
