package com.invenico.maas.billing.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MakeInvoicePaymentRequest {

    @NotNull(message = "Invoice should be provided")
    private Long invoiceId;
}
