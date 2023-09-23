package com.invenico.maas.claims.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateTariffRequest {

    @NotNull
    private String tariffNo;

    private String mods;

    @Min(value = 0)
    @NotNull(message = "quantity should be provided")
    private BigDecimal quantity;

    @Min(value = 2023)
    private Integer year;

    @Min(0)
    private Integer month;

    private String days;

    private String narrative;

    @NotNull(message = "Fees charged should be provided")
    private BigDecimal feesCharged;
}
