package com.invenico.maas.billing.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invenico.maas.billing.enums.PaymentMethod;
import com.invenico.maas.members.enums.Currency;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class MakeIndividualPaymentRequest {

    @NotNull(message = "Invoice should be provided")
    private Long invoiceId;

    @NotNull(message = "Individual group should be provided")
    private Long individualId;

    @DecimalMin("0.00")
    @NotNull(message = "Amount should be provided")
    private BigDecimal amount;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd", locale = "en_ZW", timezone = "Africa/Harare")
    private LocalDate paymentDate;

    @NotNull(message = "Payment method should be provided")
    private PaymentMethod paymentMethod;

    @NotNull(message = "Currency should be provided")
    private Currency currency;

}
