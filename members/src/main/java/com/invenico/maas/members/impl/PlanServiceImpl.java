package com.invenico.maas.members.impl;

import com.invenico.maas.commons.exceptions.InvalidArgumentException;
import com.invenico.maas.commons.service.ReadBaseServiceImpl;
import com.invenico.maas.members.dto.request.CreateBenefitRequest;
import com.invenico.maas.members.dto.request.CreatePlanRequest;
import com.invenico.maas.members.dto.request.CreateRateRequest;
import com.invenico.maas.members.dto.request.UpdatePlanRequest;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.model.Benefit;
import com.invenico.maas.members.model.Plan;
import com.invenico.maas.members.model.Rate;
import com.invenico.maas.members.repository.BenefitRepository;
import com.invenico.maas.members.repository.PlanRepository;
import com.invenico.maas.members.repository.RateRepository;
import com.invenico.maas.members.service.PlanSchemeService;
import com.invenico.maas.members.service.PlanService;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

import static com.invenico.maas.commons.BeanValidator.validate;
import static com.invenico.maas.commons.ObjectMap.mapToEntity;
import static com.invenico.maas.commons.ObjectMap.updateEntity;

@Service
public class PlanServiceImpl extends ReadBaseServiceImpl<Plan> implements PlanService {

    private final PlanRepository planRepository;

    private final PlanSchemeService planSchemeService;

    private final RateRepository rateRepository;
    private final BenefitRepository benefitRepository;

    public PlanServiceImpl(PlanRepository planRepository, PlanSchemeService planSchemeService,
                           RateRepository rateRepository,
                           BenefitRepository benefitRepository) {
        super(planRepository);
        this.planRepository = planRepository;
        this.planSchemeService = planSchemeService;
        this.rateRepository = rateRepository;
        this.benefitRepository = benefitRepository;
    }

    @Override
    public Plan createPlan(CreatePlanRequest request) {
        validate(request);

        val anyMatch = request.getRates()
                .stream()
                .anyMatch(createRateRequest -> createRateRequest.getMinAge() > createRateRequest.getMaxAge());

        if (anyMatch) {
            throw new InvalidArgumentException("Minimum age should be less than max age");
        }

        val planScheme = planSchemeService.findById(request.getPlanSchemeId());
        Plan plan = new Plan();
        plan.setName(request.getName());
        plan.setCurrency(request.getCurrency());
        plan.setPlanScheme(planScheme);

        plan = planRepository.save(plan);

        val benefits = request.getBenefits()
                .stream()
                .map(createBenefitRequest -> mapToEntity(createBenefitRequest, Benefit.class))
                .collect(Collectors.toSet());

        val rates = request.getRates()
                .stream()
                .map(createRateRequest -> mapToEntity(createRateRequest, Rate.class))
                .collect(Collectors.toSet());

        plan.setRates(rates);
        plan.setBenefits(benefits);

        return planRepository.save(plan);
    }

    @Override
    public Plan updatePlan(UpdatePlanRequest request) {
        validate(request);

        val plan = findById(request.getId());

        updateEntity(plan, request);
        return planRepository.save(plan);
    }

    @Override
    public Page<Plan> findAllByCurrency(PageRequest pageRequest, Currency currency) {
        return planRepository.findAllByCurrency(currency, pageRequest);
    }

    @Override
    public Page<Plan> findAllByScheme(PageRequest pageRequest, long planSchemeId) {
        return planRepository.findAllByPlanSchemeId(planSchemeId, pageRequest);
    }

}
