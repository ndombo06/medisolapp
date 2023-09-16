package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateTariffRequest {

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Tariff number should be provided")
    private String tariffNo;

    @NotBlank(message = "Description should be provided")
    private String description;

    @DecimalMin("0.00")
    @NotNull(message = "Fees should be provided")
    private BigDecimal fees;

    @NotNull(message = "Benefit should be provided")
    private Long benefitId;

}
