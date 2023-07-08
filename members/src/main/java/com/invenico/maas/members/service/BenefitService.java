package com.invenico.maas.members.service;

import com.invenico.maas.members.dto.request.CreateBenefitRequest;
import com.invenico.maas.members.model.Benefit;

public interface BenefitService {
    Benefit createBenefit(CreateBenefitRequest request);

    Benefit updateBenefit(CreateBenefitRequest request);

    void deleteBenefit(long planId, long benefitId);

    Benefit findBenefit(long planId, long benefitId);
}
