package com.invenico.maas.members.api;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.members.dto.request.CreateBenefitRequest;
import com.invenico.maas.members.model.Benefit;
import com.invenico.maas.members.service.BenefitService;
import com.invenico.maas.usermanager.permissions.CanCreatePlanBenefit;
import com.invenico.maas.usermanager.permissions.CanDeletePlanBenefit;
import com.invenico.maas.usermanager.permissions.CanUpdatePlanBenefit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@RequestMapping("/v1/benefits")
public class BenefitRestController {

    private final BenefitService benefitService;

    public BenefitRestController(BenefitService benefitService) {
        this.benefitService = benefitService;
    }

    @PostMapping
    @CanCreatePlanBenefit
    @Audit(resource = "Member Plans", action = "Create Benefit", actionType = ActionType.CREATE)
    public Benefit createBenefit(@RequestBody CreateBenefitRequest request) {
        return benefitService.createBenefit(request);
    }

    @PutMapping("/{benefitId}")
    @CanUpdatePlanBenefit
    @Audit(resource = "Member Plans", action = "Update Benefit", actionType = ActionType.UPDATE)
    public Benefit updateBenefit(@RequestBody CreateBenefitRequest request,
                                 @PathVariable long benefitId) {
        request.setId(benefitId);
        return benefitService.updateBenefit(request);
    }

    @DeleteMapping("/{benefitId}")
    @CanDeletePlanBenefit
    @Audit(resource = "Member Plans", action = "Delete Benefit", actionType = ActionType.DELETE)
    public GenericResponse deleteBenefit(@PathVariable long benefitId) {
        benefitService.delete(benefitId);
        return new GenericResponse("Benefit successfully deleted");
    }

    @GetMapping("/{benefitId}")
    public Benefit getBenefitById(@PathVariable long benefitId) {
        return benefitService.findById(benefitId);
    }

    @GetMapping("/all")
    public Collection<Benefit> getAllBenefits() {
        return benefitService.findAll();
    }

    @GetMapping("/{page}/{size}")
    public Page<Benefit> getBenefits(@PathVariable int page,
                                     @PathVariable int size,
                                     @RequestParam(required = false) String search) {
        return benefitService.findAll(PageRequest.of(page, size), search);
    }
}