package com.invenico.maas.billing.impl;

import com.invenico.maas.billing.dto.request.ConvertCurrencyRequest;
import com.invenico.maas.billing.dto.request.CreateExchangeRateRequest;
import com.invenico.maas.billing.dto.response.ExchangeRateResponse;
import com.invenico.maas.billing.model.ExchangeRate;
import com.invenico.maas.billing.repository.ExchangeRateRepository;
import com.invenico.maas.billing.service.ExchangeRateService;
import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.commons.service.ReadBaseServiceImpl;
import com.invenico.maas.members.enums.Currency;
import lombok.val;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class ExchangeRateServiceImpl extends ReadBaseServiceImpl<ExchangeRate> implements ExchangeRateService {

    private final ExchangeRateRepository exchangeRateRepository;

    public ExchangeRateServiceImpl(ExchangeRateRepository exchangeRateRepository) {
        super(exchangeRateRepository);
        this.exchangeRateRepository = exchangeRateRepository;
    }

    @Override
    public ExchangeRate createExchangeRate(CreateExchangeRateRequest request) {

        val exchangeRate = exchangeRateRepository.findByCurrency(request.getCurrency())
                .orElse(new ExchangeRate());

        if (request.isDefaultCurrency()) {
            val defaultCurrency = exchangeRateRepository.findByDefaultCurrencyIsTrue();

            if (defaultCurrency.isPresent() && defaultCurrency.get().getCurrency() != exchangeRate.getCurrency()) {
                throw new InvalidRequestException("Default currency already exist");
            }
        }

        exchangeRate.setCurrency(request.getCurrency());
        exchangeRate.setDefaultCurrency(request.isDefaultCurrency());
        exchangeRate.setRateToDefaultCurrency(request.getRateToDefaultCurrency());
        return exchangeRateRepository.save(exchangeRate);
    }

    @Override
    public ExchangeRateResponse convertCurrency(ConvertCurrencyRequest request) {

        val multiplier = convertToCurrencyMultiplier(request.getSourceCurrency(), request.getDestinationCurrency());
        val amount = request.getAmount()
                .multiply(multiplier);
        return new ExchangeRateResponse(request.getSourceCurrency(), request.getDestinationCurrency(),
                request.getAmount(), amount);
    }

    private ExchangeRate findByCurrency(Currency currency) {
        return exchangeRateRepository.findByCurrency(currency)
                .orElseThrow(() -> new RecordNotFoundException("Currency not found"));
    }

    public BigDecimal convertToCurrencyMultiplier(Currency sourceCurrencyCode, Currency destinationCurrencyCode) {

        val source = findByCurrency(sourceCurrencyCode);
        val destination = findByCurrency(destinationCurrencyCode);

        if (source == destination)
            return new BigDecimal(1);

        if (source.isDefaultCurrency()) {
            return destination.getRateToDefaultCurrency();
        }

        if (destination.isDefaultCurrency()) {
            return new BigDecimal(1).divide(source.getRateToDefaultCurrency(), 2, RoundingMode.HALF_UP);
        }

        return destination.getRateToDefaultCurrency().divide(source.getRateToDefaultCurrency(), 2, RoundingMode.HALF_UP);
    }
}
