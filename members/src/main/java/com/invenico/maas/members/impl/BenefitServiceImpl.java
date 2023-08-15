package com.invenico.maas.members.impl;

import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.commons.service.ReadBaseServiceImpl;
import com.invenico.maas.members.dto.request.CreateBenefitRequest;
import com.invenico.maas.members.model.Benefit;
import com.invenico.maas.members.repository.BenefitRepository;
import com.invenico.maas.members.service.BenefitService;
import lombok.val;
import org.springframework.stereotype.Service;

import static com.invenico.maas.commons.BeanValidator.validate;
import static com.invenico.maas.commons.ObjectMap.mapToEntity;
import static com.invenico.maas.commons.ObjectMap.updateEntity;

@Service
public class BenefitServiceImpl extends ReadBaseServiceImpl<Benefit> implements BenefitService {

    private final BenefitRepository benefitRepository;

    public BenefitServiceImpl(BenefitRepository benefitRepository) {
        super(benefitRepository);
        this.benefitRepository = benefitRepository;
    }

    @Override
    public Benefit createBenefit(CreateBenefitRequest request) {
        validate(request);

        val benefit = mapToEntity(request, Benefit.class);
        return benefitRepository.save(benefit);
    }

    @Override
    public Benefit updateBenefit(CreateBenefitRequest request) {
        validate(request);

        val benefit = findById(request.getId());

        updateEntity(benefit, request);

        return benefitRepository.save(benefit);
    }

    @Override
    public Benefit findById(Long benefitId) {
        return benefitRepository.findById(benefitId)
                .orElseThrow(() -> new RecordNotFoundException("Benefit record not found"));
    }
}
