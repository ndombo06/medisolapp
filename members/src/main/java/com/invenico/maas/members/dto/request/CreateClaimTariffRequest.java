package com.invenico.maas.members.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class CreateClaimTariffRequest {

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
