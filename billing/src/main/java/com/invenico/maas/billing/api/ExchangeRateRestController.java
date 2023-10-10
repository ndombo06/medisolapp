package com.invenico.maas.billing.api;

import com.invenico.maas.billing.dto.request.ConvertCurrencyRequest;
import com.invenico.maas.billing.dto.request.CreateExchangeRateRequest;
import com.invenico.maas.billing.dto.response.ExchangeRateResponse;
import com.invenico.maas.billing.model.ExchangeRate;
import com.invenico.maas.billing.service.ExchangeRateService;
import com.invenico.maas.commons.GenericResponse;
import java.util.Collection;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/exchange-rates")
public class ExchangeRateRestController {

    private final ExchangeRateService exchangeRateService;

    public ExchangeRateRestController(ExchangeRateService exchangeRateService) {
        this.exchangeRateService = exchangeRateService;
    }

    @PostMapping
    public ExchangeRate createExchangeRate(@RequestBody CreateExchangeRateRequest request) {
        return exchangeRateService.createExchangeRate(request);
    }

    @GetMapping("/convert")
    public ExchangeRateResponse convertCurrency(@RequestBody ConvertCurrencyRequest request) {
        return exchangeRateService.convertCurrency(request);
    }

    @GetMapping
    public Collection<ExchangeRate> getAllExchangeRate() {
        return exchangeRateService.findAll();
    }

    @GetMapping("/{exchangeRateId}")
    public ExchangeRate getExchangeRateById(@PathVariable long exchangeRateId) {
        return exchangeRateService.findById(exchangeRateId);
    }

    @DeleteMapping("/{exchangeRateId}")
    public GenericResponse delete(@PathVariable long exchangeRateId) {
        exchangeRateService.delete(exchangeRateId);
        return new GenericResponse("Exchange rate successfully deleted");
    }
}
