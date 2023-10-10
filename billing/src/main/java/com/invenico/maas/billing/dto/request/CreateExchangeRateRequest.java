package com.invenico.maas.billing.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.invenico.maas.members.enums.Currency;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class CreateExchangeRateRequest {

    private boolean defaultCurrency;

    @NotNull(message = "Rate should be provided")
    private BigDecimal rateToDefaultCurrency;

    @NotNull(message = "Currency should be provided")
    private Currency currency;

    @JsonIgnore
    private long id;
}
