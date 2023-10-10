package com.invenico.maas.members.impl;

import static com.invenico.maas.commons.BeanValidator.validate;
import static com.invenico.maas.commons.ObjectMap.mapToEntity;
import static com.invenico.maas.commons.ObjectMap.updateEntity;

import com.invenico.maas.commons.exceptions.InvalidArgumentException;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.commons.service.ReadBaseServiceImpl;
import com.invenico.maas.members.dto.request.CreateRateRequest;
import com.invenico.maas.members.model.Rate;
import com.invenico.maas.members.repository.RateRepository;
import com.invenico.maas.members.service.PlanService;
import com.invenico.maas.members.service.RateService;
import lombok.val;
import org.springframework.stereotype.Service;

@Service
public class RateServiceImpl extends ReadBaseServiceImpl<Rate> implements RateService {

    private final RateRepository rateRepository;

    private final PlanService planService;

    public RateServiceImpl(RateRepository rateRepository, PlanService planService) {
        super(rateRepository);
        this.rateRepository = rateRepository;
        this.planService = planService;
    }

    @Override
    public Rate createRate(CreateRateRequest request) {
        validate(request);

        val plan = planService.findById(request.getPlanId());

        val rate = mapToEntity(request, Rate.class);
        rate.setPlanId(plan.getId());
        return rateRepository.save(rate);
    }

    @Override
    public void deleteRate(long planId, long rateId) {
        val rate = findById(rateId);
        if (rate.getPlanId() != planId) {
            throw new InvalidArgumentException("Invalid rate provided");
        }
        rateRepository.deleteById(rateId);
    }

    @Override
    public Rate updateRate(CreateRateRequest request) {
        validate(request);

        val plan = planService.findById(request.getPlanId());
        val rate = findById(request.getId());
        updateEntity(request, Rate.class);
        rate.setPlanId(plan.getId());
        return rateRepository.save(rate);
    }

    @Override
    public Rate findRate(long planId, long rateId) {
        return rateRepository.findByIdAndPlanId(rateId, planId)
                .orElseThrow(() -> new RecordNotFoundException("Rate record not found"));
    }
}
