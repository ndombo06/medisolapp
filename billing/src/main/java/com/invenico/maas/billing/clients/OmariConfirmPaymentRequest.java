package com.invenico.maas.billing.clients;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OmariConfirmPaymentRequest {

    private String transactionReference;
    private String otp;
    private String omariMobile;
}
