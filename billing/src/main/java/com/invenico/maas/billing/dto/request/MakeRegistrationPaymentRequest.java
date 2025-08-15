package com.invenico.maas.billing.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MakeRegistrationPaymentRequest {

    @NotNull(message = "Member is should be provided")
    private Long memberId;
}
