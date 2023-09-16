package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.invenico.maas.members.model.WaitingPolicyPolicy;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateBenefitRequest {

    @JsonIgnore
    private Long id;

    @NotBlank(message = "Benefit name should be provided")
    private String name;

    private boolean preAuthRequired = false;

    private WaitingPolicyPolicy waitingPolicy;
}
