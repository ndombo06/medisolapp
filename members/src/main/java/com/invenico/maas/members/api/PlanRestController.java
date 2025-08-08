package com.invenico.maas.members.api;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.members.dto.request.CreatePlanBenefitRequest;
import com.invenico.maas.members.dto.request.CreatePlanRequest;
import com.invenico.maas.members.dto.request.UpdatePlanRequest;
import com.invenico.maas.members.dto.response.PlanBenefitResponse;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.model.Plan;
import com.invenico.maas.members.service.PlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/plans")
public class PlanRestController {

    private final PlanService planService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('CREATE_PLAN', 'SUPER_ADMIN', 'ADMIN')")
    @Audit(resource = "Member Plans", action = "Create Plan", actionType = ActionType.CREATE)
    public Plan createPlan(@RequestBody CreatePlanRequest request) {
        return planService.createPlan(request);
    }

    @PutMapping("/{planId}")
    @PreAuthorize("hasAnyAuthority('UPDATE_PLAN', 'SUPER_ADMIN', 'ADMIN')")
    @Audit(resource = "Member Plans", action = "Update Plan", actionType = ActionType.UPDATE)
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

    @PostMapping("/{planId}/benefits")
    @PreAuthorize("hasAnyAuthority('CREATE_PLAN', 'SUPER_ADMIN', 'ADMIN')")
    @Audit(resource = "Member Plans", action = "Create Plan Benefit", actionType = ActionType.CREATE)
    public PlanBenefitResponse createBenefit(@PathVariable long planId,
                                             @RequestBody CreatePlanBenefitRequest request) {
        request.setPlanId(planId);
        return planService.createBenefit(request);
    }

    @DeleteMapping("/{planId}/benefits/{benefitId}")
    @PreAuthorize("hasAnyAuthority('DELETE_PLAN', 'SUPER_ADMIN', 'ADMIN')")
    @Audit(resource = "Member Plans", action = "Delete Plan Benefit", actionType = ActionType.DELETE)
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
