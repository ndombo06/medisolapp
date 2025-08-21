package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ApproveSmeRequest {

    @JsonIgnore
    @NotBlank(message = "SME id is required")
    private String smeId;

    @NotBlank(message = "remarks are required")
    private String remarks;

    private boolean approved;
}
