package com.invenico.maas.billing.dto.request;

import com.invenico.maas.members.enums.Currency;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ConvertCurrencyRequest {

    @NotNull(message = "Source currency should be provided")
    private Currency sourceCurrency;

    @NotNull(message = "Destination currency should be provided")
    private Currency destinationCurrency;

    @DecimalMin("0.00")
    @NotNull(message = "Amount should be provided")
    private BigDecimal amount;
}
