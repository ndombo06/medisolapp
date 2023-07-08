package com.invenico.maas.members.service;

import com.invenico.maas.members.dto.request.CreateRateRequest;
import com.invenico.maas.members.model.Rate;

public interface RateService {
    Rate createRate(CreateRateRequest request);

    void deleteRate(long planId, long rateId);

    Rate updateRate(CreateRateRequest request);

    Rate findRate(long planId, long rateId);
}
