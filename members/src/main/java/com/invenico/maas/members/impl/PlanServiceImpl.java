package com.invenico.maas.members.impl;

import static com.invenico.maas.commons.BeanValidator.validate;
import static com.invenico.maas.commons.ObjectMap.mapToEntity;
import static com.invenico.maas.commons.ObjectMap.updateEntity;
import static java.util.Objects.isNull;

import com.invenico.maas.commons.exceptions.InvalidArgumentException;
import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.commons.service.ReadBaseServiceImpl;
import com.invenico.maas.members.dto.request.CreatePlanBenefitRequest;
import com.invenico.maas.members.dto.request.CreatePlanRequest;
import com.invenico.maas.members.dto.request.UpdatePlanRequest;
import com.invenico.maas.members.dto.response.PlanBenefitResponse;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.model.Benefit;
import com.invenico.maas.members.model.Plan;
import com.invenico.maas.members.model.PlanBenefit;
import com.invenico.maas.members.model.PlanBenefitId;
import com.invenico.maas.members.model.Rate;
import com.invenico.maas.members.repository.PlanBenefitRepository;
import com.invenico.maas.members.repository.PlanRepository;
import com.invenico.maas.members.service.BenefitService;
import com.invenico.maas.members.service.PlanSchemeService;
import com.invenico.maas.members.service.PlanService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
public class PlanServiceImpl extends ReadBaseServiceImpl<Plan> implements PlanService {

    private final PlanRepository planRepository;

    private final PlanSchemeService planSchemeService;

    private final BenefitService benefitService;

    private final PlanBenefitRepository planBenefitRepository;

    public PlanServiceImpl(PlanRepository planRepository, PlanSchemeService planSchemeService,
                           BenefitService benefitService, PlanBenefitRepository planBenefitRepository) {
        super(planRepository);
        this.planRepository = planRepository;
        this.planSchemeService = planSchemeService;
        this.benefitService = benefitService;
        this.planBenefitRepository = planBenefitRepository;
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
        plan.setGlobalLimit(request.getGlobalLimit());

        val persistedPlan = planRepository.save(plan);

        val rates = request.getRates()
                .stream()
                .map(createRateRequest -> mapToEntity(createRateRequest, Rate.class))
                .collect(Collectors.toSet());

        persistedPlan.setRates(rates);

        return planRepository.save(persistedPlan);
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

    @Override
    public PlanBenefitResponse createBenefit(CreatePlanBenefitRequest request) {
        validate(request);

        if (!request.isUseGlobalLimit() && isNull(request.getBenefitLimit())) {
            throw new InvalidRequestException("Benefit limit should be provided");
        }

        val plan = findById(request.getPlanId());
        val benefit = benefitService.findById(request.getBenefitId());
        PlanBenefitId id = new PlanBenefitId();
        id.setBenefit(benefit);
        id.setPlan(plan);

        PlanBenefit planBenefit = new PlanBenefit();
        planBenefit.setBenefitLimit(request.getBenefitLimit());
        planBenefit.setId(id);
        planBenefit.setUseGlobalLimit(request.isUseGlobalLimit());

        return PlanBenefitResponse.fromEntity(planBenefitRepository.save(planBenefit));
    }

    @Override
    public PlanBenefitResponse updateBenefit(CreatePlanBenefitRequest request) {
        validate(request);

        if (!request.isUseGlobalLimit() && isNull(request.getBenefitLimit())) {
            throw new InvalidRequestException("Benefit limit should be provided");
        }

        PlanBenefit planBenefit = planBenefitRepository.findByIdPlanIdAndIdBenefitId(request.getPlanId(),
                        request.getBenefitId())
                .orElseThrow(() -> new RecordNotFoundException("Plane benefit record not found"));

        planBenefit.setBenefitLimit(request.getBenefitLimit());
        planBenefit.setUseGlobalLimit(request.isUseGlobalLimit());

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
    public List<PlanBenefit> findAllPlanBenefitByPlanId(Long id) {
        return planBenefitRepository.findAllByIdPlanId(id);
    }

    @Override
    public List<Benefit> findAllBenefitByPlanId(Long id) {
        return planBenefitRepository.findAllByIdPlanId(id)
            .stream()
            .map(planBenefit -> planBenefit.getId().getBenefit())
            .toList();
    }

}
