package com.invenico.maas.claims.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CalculateTariffRewardRequest {

    @NotNull
    private String tariffNo;

    @Min(value = 0)
    @NotNull(message = "quantity should be provided")
    private BigDecimal quantity;

    @NotNull(message = "Fees charged should be provided")
    private BigDecimal feesCharged;

}
