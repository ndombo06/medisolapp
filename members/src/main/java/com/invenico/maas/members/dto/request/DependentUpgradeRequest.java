package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.members.model.Address;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class DependentUpgradeRequest {

    @NotNull(message = "Member id is required")
    private Long memberId;

    private Long planId;

    private Long serviceProviderId;

    private Address address;

    private boolean primaryMemberDeceased;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate deceasedDate;
}
