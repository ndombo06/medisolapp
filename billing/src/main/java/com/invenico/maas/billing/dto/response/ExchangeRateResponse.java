package com.invenico.maas.billing.dto.response;

import com.invenico.maas.members.enums.Currency;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ExchangeRateResponse {

    private Currency sourceCurrency;

    private Currency destinationCurrency;

    private BigDecimal sourceAmount;

    private BigDecimal destinationAmount;

    public ExchangeRateResponse(Currency sourceCurrency, Currency destinationCurrency,
                                BigDecimal sourceAmount, BigDecimal destinationAmount) {
        this.sourceCurrency = sourceCurrency;
        this.destinationCurrency = destinationCurrency;
        this.sourceAmount = sourceAmount;
        this.destinationAmount = destinationAmount;
    }
}
