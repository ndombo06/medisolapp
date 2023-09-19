package com.invenico.maas.members.repository;

import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.members.model.Tariff;

import java.util.Optional;

public interface TariffRepository extends BaseRepository<Tariff> {
    Optional<Tariff> findByTariffNo(String tariffNo);
}
