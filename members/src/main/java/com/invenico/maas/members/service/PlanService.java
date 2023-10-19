package com.invenico.maas.members.service;

import com.invenico.maas.commons.service.ReadBaseService;
import com.invenico.maas.members.dto.request.CreatePlanBenefitRequest;
import com.invenico.maas.members.dto.request.CreatePlanRequest;
import com.invenico.maas.members.dto.request.UpdatePlanRequest;
import com.invenico.maas.members.dto.response.PlanBenefitResponse;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.model.Benefit;
import com.invenico.maas.members.model.Plan;
import com.invenico.maas.members.model.PlanBenefit;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

public interface PlanService extends ReadBaseService<Plan> {
    Plan createPlan(CreatePlanRequest request);

    Plan updatePlan(UpdatePlanRequest request);

    Page<Plan> findAllByCurrency(PageRequest pageRequest, Currency currency);

    Page<Plan> findAllByScheme(PageRequest pageRequest, long planSchemeId);

    PlanBenefitResponse createBenefit(CreatePlanBenefitRequest request);

    PlanBenefitResponse updateBenefit(CreatePlanBenefitRequest request);

    void deleteBenefit(long planId, long benefitId);

    PlanBenefitResponse findBenefit(long planId, long benefitId);

    Page<PlanBenefitResponse> findAllPlanBenefitsByPlanId(long planId, PageRequest pageRequest);

    List<PlanBenefit> findAllPlanBenefitByPlanId(Long id);

    List<Benefit> findAllBenefitByPlanId(Long id);
}
