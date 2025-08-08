package com.invenico.maas.members.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ApproveVendorRequest {

    @JsonIgnore
    @NotBlank(message = "vendor id is required")
    private String vendorId;

    @NotBlank(message = "remarks are required")
    private String remarks;

    private boolean approved;
}
