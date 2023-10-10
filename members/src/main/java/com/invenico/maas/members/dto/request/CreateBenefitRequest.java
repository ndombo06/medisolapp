package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.invenico.maas.members.model.WaitingPeriod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateBenefitRequest {

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Benefit name should be provided")
    private String name;

    private boolean preAuthRequired = false;

    @NotNull(message = "Waiting period should be provided")
    private WaitingPeriod waitingPeriod;

}
