package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreatePlanSchemeRequest {

    @JsonIgnore
    private long id;

    @NotBlank(message = "Scheme name should be provided")
    private String name;

    @Min(value = 1, message = "Invoicing date should be greater than 1")
    @Max(value = 31, message = "Invoicing date should be less than 31")
    private int invoicingDate;

    @Min(value = 1, message = "Invoicing date should be greater than 1")
    @Max(value = 31, message = "Invoicing date should be less than 31")
    private int paymentDate;

    @PositiveOrZero(message = "Grace period should not be negative")
    private int gracePeriod;

    @PositiveOrZero(message = "Daily interest should not be negative")
    private double dailyInterest;

    @PositiveOrZero(message = "Waiting period should not be negative")
    private int waitingPeriod = 0;
}
