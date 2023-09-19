package com.invenico.maas.members.service;

import com.invenico.maas.commons.service.ReadBaseService;
import com.invenico.maas.members.dto.request.CreateTariffRequest;
import com.invenico.maas.members.model.Tariff;
import org.springframework.web.multipart.MultipartFile;

public interface TariffsService extends ReadBaseService<Tariff> {

    Tariff createTariff(CreateTariffRequest request);

    Tariff updateTariff(CreateTariffRequest request);

    void importTariffs(MultipartFile file, Long benefitId);

    Tariff findByTariffCode(String tariffNo);
}
