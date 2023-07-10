package com.invenico.maas.members.impl;

import com.invenico.maas.commons.exceptions.InvalidArgumentException;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.commons.service.ReadBaseServiceImpl;
import com.invenico.maas.members.dto.request.CreateBenefitRequest;
import com.invenico.maas.members.model.Benefit;
import com.invenico.maas.members.repository.BenefitRepository;
import com.invenico.maas.members.service.BenefitService;
import com.invenico.maas.members.service.PlanService;
import lombok.val;
import org.springframework.stereotype.Service;

import static com.invenico.maas.commons.BeanValidator.validate;
import static com.invenico.maas.commons.ObjectMap.mapToEntity;
import static com.invenico.maas.commons.ObjectMap.updateEntity;

@Service
public class BenefitServiceImpl extends ReadBaseServiceImpl<Benefit> implements BenefitService {

    private final BenefitRepository benefitRepository;

    private final PlanService planService;

    public BenefitServiceImpl(BenefitRepository benefitRepository, PlanService planService) {
        super(benefitRepository);
        this.benefitRepository = benefitRepository;
        this.planService = planService;
    }

    @Override
    public Benefit createBenefit(CreateBenefitRequest request) {
        validate(request);

        val plan = planService.findById(request.getPlanId());

        val benefit = mapToEntity(request, Benefit.class);
        benefit.setPlanId(plan.getId());
        return benefitRepository.save(benefit);
    }

    @Override
    public Benefit updateBenefit(CreateBenefitRequest request) {
        validate(request);

        val plan = planService.findById(request.getPlanId());

        val benefit = findById(request.getId());

        benefit.setPlanId(plan.getId());
        updateEntity(benefit, request);

        return benefitRepository.save(benefit);
    }

    @Override
    public void deleteBenefit(long planId, long benefitId) {
        val benefit = findById(benefitId);
        if (benefit.getPlanId() != planId) {
            throw new InvalidArgumentException("Invalid benefit provided");
        }
        benefitRepository.deleteById(benefitId);
    }

    @Override
    public Benefit findBenefit(long planId, long benefitId) {
        return benefitRepository.findByIdAndPlanId(benefitId, planId)
                .orElseThrow(() -> new RecordNotFoundException("Benefit record not found"));
    }
}
