package com.invenico.maas.billing.dto.request;

import com.invenico.maas.members.enums.Currency;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class MakeVendorInvoicePaymentRequest {

    @NotNull(message = "Invoice should be provided")
    private Long invoiceId;

    @DecimalMin("0.00")
    @NotNull(message = "Amount should be provided")
    private BigDecimal amount;

    @NotNull(message = "Currency should be provided")
    private Currency currency;

    @NotBlank(message = "Vendor id is required")
    private String vendorId;

}
