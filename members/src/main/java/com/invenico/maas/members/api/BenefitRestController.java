package com.invenico.maas.members.api;

import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.members.dto.request.CreateBenefitRequest;
import com.invenico.maas.members.model.Benefit;
import com.invenico.maas.members.service.BenefitService;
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
    public Benefit createBenefit(@RequestBody CreateBenefitRequest request) {
        return benefitService.createBenefit(request);
    }

    @PutMapping("/{benefitId}")
    public Benefit updateBenefit(@RequestBody CreateBenefitRequest request,
                                 @PathVariable long benefitId) {
        request.setId(benefitId);
        return benefitService.updateBenefit(request);
    }

    @DeleteMapping("/{benefitId}")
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
