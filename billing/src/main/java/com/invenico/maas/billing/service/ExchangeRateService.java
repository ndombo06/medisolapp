package com.invenico.maas.billing.service;

import com.invenico.maas.billing.dto.request.ConvertCurrencyRequest;
import com.invenico.maas.billing.dto.request.CreateExchangeRateRequest;
import com.invenico.maas.billing.dto.response.ExchangeRateResponse;
import com.invenico.maas.billing.model.ExchangeRate;
import com.invenico.maas.commons.service.ReadBaseService;

public interface ExchangeRateService extends ReadBaseService<ExchangeRate> {
    ExchangeRate createExchangeRate(CreateExchangeRateRequest request);

    ExchangeRateResponse convertCurrency(ConvertCurrencyRequest request);
}
