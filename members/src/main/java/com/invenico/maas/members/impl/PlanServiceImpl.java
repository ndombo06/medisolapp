package com.invenico.maas.members.impl;

import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.commons.service.ReadBaseServiceImpl;
import com.invenico.maas.members.dto.request.CreatePlanBenefitRequest;
import com.invenico.maas.members.dto.request.CreatePlanRequest;
import com.invenico.maas.members.dto.request.UpdatePlanRequest;
import com.invenico.maas.members.dto.response.PlanBenefitResponse;
import com.invenico.maas.members.enums.BillingCycle;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.model.Benefit;
import com.invenico.maas.members.model.Plan;
import com.invenico.maas.members.model.PlanBenefit;
import com.invenico.maas.members.model.PlanBenefitId;
import com.invenico.maas.members.repository.PlanBenefitRepository;
import com.invenico.maas.members.repository.PlanRepository;
import com.invenico.maas.members.service.BenefitService;
import com.invenico.maas.members.service.PlanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

import static com.invenico.maas.commons.BeanValidator.validate;
import static com.invenico.maas.commons.ObjectMap.updateEntity;

@Slf4j
@Service
@Transactional
public class PlanServiceImpl extends ReadBaseServiceImpl<Plan> implements PlanService {

    private final PlanRepository planRepository;

    private final BenefitService benefitService;

    private final PlanBenefitRepository planBenefitRepository;

    public PlanServiceImpl(PlanRepository planRepository, BenefitService benefitService,
                           PlanBenefitRepository planBenefitRepository) {
        super(planRepository);
        this.planRepository = planRepository;
        this.benefitService = benefitService;
        this.planBenefitRepository = planBenefitRepository;
    }

    @Override
    public Plan createPlan(CreatePlanRequest request) {
        validate(request);

        boolean exists = planRepository.existsByNameAndCurrency(request.getName(), request.getCurrency());
        if (exists) {
            throw new InvalidRequestException("A plan with the same name and currency already exists.");
        }

        final Plan plan = new Plan();
        plan.setName(request.getName());
        plan.setCurrency(request.getCurrency());
        plan.setPrice(request.getPrice());
        plan.setVisitLimit(request.getVisitLimit());
        plan.setBillingCycle(BillingCycle.YEARLY);

        return planRepository.save(plan);
    }

    @Override
    public Plan updatePlan(UpdatePlanRequest request) {
        validate(request);

        final Plan plan = findById(request.getId());

        boolean isNameChanged = plan.getName() != request.getName();
        boolean isCurrencyChanged = plan.getCurrency() != request.getCurrency();

        if ((isNameChanged || isCurrencyChanged) &&
                planRepository.existsByNameAndCurrency(request.getName(), request.getCurrency())) {
            throw new InvalidRequestException("A plan with the same name and currency already exists.");
        }

        updateEntity(plan, request);
        return planRepository.save(plan);
    }


    @Override
    public Page<Plan> findAllByCurrency(PageRequest pageRequest, Currency currency) {
        return planRepository.findAllByCurrency(currency, pageRequest);
    }

    @Override
    public PlanBenefitResponse createBenefit(CreatePlanBenefitRequest request) {
        validate(request);

        final Plan plan = findById(request.getPlanId());
        final Benefit benefit = benefitService.findById(request.getBenefitId());

        final PlanBenefitId id = new PlanBenefitId(plan, benefit); // use a constructor if supported

        if (planBenefitRepository.existsById(id)) {
            throw new InvalidRequestException("Benefit already assigned to the plan.");
        }

        final PlanBenefit planBenefit = new PlanBenefit();
        planBenefit.setId(id);

        return PlanBenefitResponse.fromEntity(planBenefitRepository.save(planBenefit));
    }

    @Override
    public void deleteBenefit(long planId, long benefitId) {
        planBenefitRepository.deleteByIdPlanIdAndIdBenefitId(planId, benefitId);
    }

    @Override
    public PlanBenefitResponse findBenefit(long planId, long benefitId) {
        return planBenefitRepository.findByIdPlanIdAndIdBenefitId(planId, benefitId)
                .map(PlanBenefitResponse::fromEntity)
                .orElseThrow(() -> new RecordNotFoundException("Plane benefit record not found"));
    }

    @Override
    public Page<PlanBenefitResponse> findAllPlanBenefitsByPlanId(long planId, PageRequest pageRequest) {
        return planBenefitRepository.findAllByIdPlanId(planId, pageRequest)
                .map(PlanBenefitResponse::fromEntity);
    }

    @Override
    public List<PlanBenefitResponse> findAllPlanBenefitsByPlanId(Set<Long> planIds) {
        return planBenefitRepository.findAllByIdPlanIdIn(planIds)
                .stream()
                .map(PlanBenefitResponse::fromEntity)
                .toList();
    }

}
