package com.invenico.maas.members.service;

import com.invenico.maas.commons.service.ReadBaseService;
import com.invenico.maas.members.dto.request.CreateBenefitRequest;
import com.invenico.maas.members.model.Benefit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

public interface BenefitService extends ReadBaseService<Benefit> {
    Benefit createBenefit(CreateBenefitRequest request);

    Benefit updateBenefit(CreateBenefitRequest request);
}
