package com.invenico.maas.claims.api;

import com.invenico.maas.claims.dto.request.CalculateTariffRewardRequest;
import com.invenico.maas.members.dto.request.CreateClaimRequest;
import com.invenico.maas.claims.models.Claim;
import com.invenico.maas.claims.models.ClaimProcessResult;
import com.invenico.maas.claims.service.ClaimService;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@OpenAPIDefinition
@RestController
@RequestMapping("/v1/claims")
public class ClaimRestController {

    private final ClaimService claimService;

    public ClaimRestController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @PostMapping
    public Claim createClaim(@RequestBody CreateClaimRequest request) {
        return claimService.createClaim(request);
    }

    @GetMapping("/service-providers/{serviceProviderId}/{page}/{size}")
    public Page<Claim> getAllClaimsByServiceProvider(@PathVariable long serviceProviderId,
                                                     @PathVariable int page,
                                                     @PathVariable int size) {
        return claimService.findAllClaimsByServiceProviderId(serviceProviderId, PageRequest.of(page, size));
    }

    @GetMapping("/{page}/{size}")
    public Page<Claim> getAllClaims(@PathVariable int page,
                                    @PathVariable int size,
                                    @RequestParam(required = false) String search) {
        return claimService.findAll(PageRequest.of(page, size), search);
    }

    @GetMapping("/{claimId}")
    public Claim getClaimById(@PathVariable long claimId) {
        return claimService.findById(claimId);
    }

    @GetMapping("/dependent/{dependentId}/{page}/{size}")
    public Page<Claim> getAllClaimsByDependentId(@PathVariable long dependentId,
                                                 @PathVariable int page,
                                                 @PathVariable int size) {
        return claimService.findAllClaimsByDependentId(dependentId, PageRequest.of(page, size));
    }

    @GetMapping("/member/{memberId}/{page}/{size}")
    public Page<Claim> getAllClaimsByMemberId(@PathVariable long memberId,
                                              @PathVariable int page,
                                              @PathVariable int size) {
        return claimService.findAllClaimsByMemberId(memberId, PageRequest.of(page, size));
    }

    @PostMapping("/tariff-calcuate")
    public ClaimProcessResult calculate(@RequestBody CalculateTariffRewardRequest request){
        return claimService.calculate(request);
    }
}
