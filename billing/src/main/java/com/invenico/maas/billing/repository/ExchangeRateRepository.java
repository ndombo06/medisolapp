package com.invenico.maas.billing.repository;

import com.invenico.maas.billing.model.ExchangeRate;
import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.members.enums.Currency;

import java.util.Optional;

public interface ExchangeRateRepository extends BaseRepository<ExchangeRate> {
    Optional<ExchangeRate> findByCurrency(Currency currency);

    Optional<ExchangeRate> findByDefaultCurrencyIsTrue();
}
