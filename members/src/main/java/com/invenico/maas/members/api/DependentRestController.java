package com.invenico.maas.members.api;

import com.invenico.maas.members.dto.request.CreateDependentRequest;
import com.invenico.maas.members.dto.response.MemberWaitingPeriodResponse;
import com.invenico.maas.members.model.Dependent;
import com.invenico.maas.members.service.DependentService;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/dependents")
public class DependentRestController {

    private final DependentService dependentService;

    public DependentRestController(DependentService dependentService) {
        this.dependentService = dependentService;
    }

    @PostMapping
    public Dependent createDependent(@RequestBody CreateDependentRequest request) {
        return dependentService.createDependent(request);
    }

    @PutMapping("/{dependentId}")
    public Dependent updateDependent(@PathVariable long dependentId,
                                     @RequestBody CreateDependentRequest request) {
        request.setId(dependentId);
        return dependentService.updateDependent(request);
    }

    @GetMapping("/{dependentId}")
    public Dependent getDependentById(@PathVariable long dependentId) {
        return dependentService.findById(dependentId);
    }

    @GetMapping("/members/{memberId}/{page}/{size}")
    public Page<Dependent> getAllDependentsByMember(@PathVariable long memberId,
                                                    @PathVariable int page,
                                                    @PathVariable int size,
                                                    @RequestParam(required = false) String searchQuery) {
        return dependentService.findAllDependentsByMemberId(PageRequest.of(page, size), memberId, searchQuery);
    }

    @GetMapping("/{dependentId}/waiting-period")
    public List<MemberWaitingPeriodResponse> getBenefitsWaitingPeriods(@PathVariable Long dependentId) {
        return dependentService.findBenefitsWaitingPeriods(dependentId);
    }

}
