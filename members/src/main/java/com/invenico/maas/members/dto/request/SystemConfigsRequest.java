package com.invenico.maas.members.dto.request;

import com.invenico.maas.commons.enums.Parameters;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SystemConfigsRequest {

    @NotNull(message = "Parameter is required")
    private Parameters parameter;

    @NotBlank(message = "Value should be provided")
    private String value;
}
