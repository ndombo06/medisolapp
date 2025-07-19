package com.invenico.maas.members.api;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.members.dto.request.CreateBenefitRequest;
import com.invenico.maas.members.model.Benefit;
import com.invenico.maas.members.service.BenefitService;
import java.util.Collection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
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
@RequestMapping("/v1/benefits")
public class BenefitRestController {

    private final BenefitService benefitService;

    public BenefitRestController(BenefitService benefitService) {
        this.benefitService = benefitService;
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('CREATE_BENEFIT', 'SUPER_ADMIN', 'ADMIN')")
    @Audit(resource = "Member Plans", action = "Create Benefit", actionType = ActionType.CREATE)
    public Benefit createBenefit(@RequestBody CreateBenefitRequest request) {
        return benefitService.createBenefit(request);
    }

    @PutMapping("/{benefitId}")
    @PreAuthorize("hasAnyAuthority('UPDATE_BENEFIT', 'SUPER_ADMIN', 'ADMIN')")
    @Audit(resource = "Member Plans", action = "Update Benefit", actionType = ActionType.UPDATE)
    public Benefit updateBenefit(@RequestBody CreateBenefitRequest request,
                                 @PathVariable long benefitId) {
        request.setId(benefitId);
        return benefitService.updateBenefit(request);
    }

    @DeleteMapping("/{benefitId}")
    @PreAuthorize("hasAnyAuthority('DELETE_BENEFIT', 'SUPER_ADMIN', 'ADMIN')")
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
