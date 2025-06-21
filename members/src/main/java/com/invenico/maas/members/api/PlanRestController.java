package com.invenico.maas.members.api;

import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.members.dto.request.CreatePlanBenefitRequest;
import com.invenico.maas.members.dto.request.CreatePlanRequest;
import com.invenico.maas.members.dto.request.CreateRateRequest;
import com.invenico.maas.members.dto.request.UpdatePlanRequest;
import com.invenico.maas.members.dto.response.PlanBenefitResponse;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.model.Plan;
import com.invenico.maas.members.model.Rate;
import com.invenico.maas.members.service.PlanService;
import com.invenico.maas.members.service.RateService;

import java.util.Collection;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/plans")
public class PlanRestController {

    private final PlanService planService;

    private final RateService rateService;

    public PlanRestController(PlanService planService, RateService rateService) {
        this.planService = planService;
        this.rateService = rateService;
    }

    @PostMapping
    public Plan createPlan(@RequestBody CreatePlanRequest request) {
        return planService.createPlan(request);
    }

    @PutMapping("/{planId}")
    public Plan updatePlan(@PathVariable long planId,
                           @RequestBody UpdatePlanRequest request) {
        request.setId(planId);
        return planService.updatePlan(request);
    }

    @GetMapping("/{planId}")
    public Plan getPlanById(@PathVariable long planId) {
        return planService.findById(planId);
    }

    @GetMapping("/{page}/{size}")
    public Page<Plan> getPaginatedPlans(@PathVariable int page,
                                        @PathVariable int size,
                                        @RequestParam(required = false) String searchQuery) {
        return planService.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC,
                "createdDate")), searchQuery);
    }

    @GetMapping("/all")
    public Collection<Plan> getAllPlans() {
        return planService.findAll();
    }

    @GetMapping("/{page}/{size}/currency")
    public Page<Plan> getPaginatedPlansByCurrency(@PathVariable int page,
                                                  @PathVariable int size,
                                                  @RequestParam Currency currency) {
        return planService.findAllByCurrency(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC,
                "createdDate")), currency);
    }

    @GetMapping("/{page}/{size}/schemes")
    public Page<Plan> getPaginatedPlansByScheme(@PathVariable int page,
                                                @PathVariable int size,
                                                @RequestParam long planSchemeId) {
        return planService.findAllByScheme(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC,
                "createdDate")), planSchemeId);
    }

    @PostMapping("/{planId}/rates")
    public Rate createRate(@PathVariable long planId,
                           @RequestBody CreateRateRequest request) {
        request.setPlanId(planId);
        return rateService.createRate(request);
    }

    @PutMapping("/{planId}/rates/{rateId}")
    public Rate updateRate(@PathVariable long planId,
                           @PathVariable long rateId,
                           @RequestBody CreateRateRequest request) {
        request.setPlanId(planId);
        request.setId(rateId);
        return rateService.updateRate(request);
    }

    @DeleteMapping("/{planId}/rates/{rateId}")
    public GenericResponse deleteRate(@PathVariable long planId,
                                      @PathVariable long rateId) {
        rateService.deleteRate(planId, rateId);
        return new GenericResponse("Rate successfully deleted");
    }

    @GetMapping("/{planId}/rates/{rateId}")
    public Rate getRateById(@PathVariable long planId,
                            @PathVariable long rateId) {
        return rateService.findRate(planId, rateId);
    }

    @PostMapping("/{planId}/benefits")
    public PlanBenefitResponse createBenefit(@PathVariable long planId,
                                             @RequestBody CreatePlanBenefitRequest request) {
        request.setPlanId(planId);
        return planService.createBenefit(request);
    }

    @PutMapping("/{planId}/benefits/{benefitId}")
    public PlanBenefitResponse updateBenefit(@PathVariable long planId,
                                             @PathVariable long benefitId,
                                             @RequestBody CreatePlanBenefitRequest request) {
        request.setPlanId(planId);
        request.setBenefitId(benefitId);
        return planService.updateBenefit(request);
    }

    @DeleteMapping("/{planId}/benefits/{benefitId}")
    public GenericResponse deleteBenefit(@PathVariable long planId,
                                         @PathVariable long benefitId) {
        planService.deleteBenefit(planId, benefitId);
        return new GenericResponse("Benefit successfully deleted");
    }

    @GetMapping("/{planId}/benefits/{benefitId}")
    public PlanBenefitResponse getBenefitById(@PathVariable long planId,
                                              @PathVariable long benefitId) {
        return planService.findBenefit(planId, benefitId);
    }

    @GetMapping("/{planId}/benefits/{page}/{size}")
    public Page<PlanBenefitResponse> getPlanBenefitsByPlanId(@PathVariable long planId,
                                                             @PathVariable int page,
                                                             @PathVariable int size) {
        return planService.findAllPlanBenefitsByPlanId(planId, PageRequest.of(page, size));
    }

}
