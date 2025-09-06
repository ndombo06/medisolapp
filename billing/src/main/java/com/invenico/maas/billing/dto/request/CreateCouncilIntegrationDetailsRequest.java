package com.invenico.maas.billing.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateCouncilIntegrationDetailsRequest {

    @NotBlank(message = "Api key is required")
    private String apiKey;

    @NotBlank(message = "Api secret is required")
    private String apiSecret;

    @NotNull(message = "Service provider is required")
    private Long serviceProviderId;
}
