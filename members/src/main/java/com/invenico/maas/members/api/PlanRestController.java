package com.invenico.maas.members.api;

import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.members.dto.request.CreateBenefitRequest;
import com.invenico.maas.members.dto.request.CreatePlanRequest;
import com.invenico.maas.members.dto.request.CreateRateRequest;
import com.invenico.maas.members.dto.request.UpdatePlanRequest;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.model.Benefit;
import com.invenico.maas.members.model.Plan;
import com.invenico.maas.members.model.Rate;
import com.invenico.maas.members.service.BenefitService;
import com.invenico.maas.members.service.PlanService;
import com.invenico.maas.members.service.RateService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@RequestMapping("/v1/plans")
public class PlanRestController {

    private final PlanService planService;

    private final BenefitService benefitService;

    private final RateService rateService;

    public PlanRestController(PlanService planService, BenefitService benefitService, RateService rateService) {
        this.planService = planService;
        this.benefitService = benefitService;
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
    public Plan getPlanById(@PathVariable long planId){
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
    public Benefit createBenefit(@PathVariable long planId,
                                 @RequestBody CreateBenefitRequest request) {
        request.setPlanId(planId);
        return benefitService.createBenefit(request);
    }

    @PutMapping("/{planId}/benefits/{benefitId}")
    public Benefit updateBenefit(@PathVariable long planId,
                                 @PathVariable long benefitId,
                                 @RequestBody CreateBenefitRequest request) {
        request.setPlanId(planId);
        request.setId(benefitId);
        return benefitService.updateBenefit(request);
    }

    @DeleteMapping("/{planId}/benefits/{benefitId}")
    public GenericResponse deleteBenefit(@PathVariable long planId,
                                         @PathVariable long benefitId) {
        benefitService.deleteBenefit(planId, benefitId);
        return new GenericResponse("Benefit successfully deleted");
    }

    @GetMapping("/{planId}/benefits/{benefitId}")
    public Benefit getBenefitById(@PathVariable long planId,
                                  @PathVariable long benefitId) {
        return benefitService.findBenefit(planId, benefitId);
    }

}
