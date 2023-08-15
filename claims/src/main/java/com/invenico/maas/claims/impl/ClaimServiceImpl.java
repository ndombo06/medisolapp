package com.invenico.maas.claims.impl;

import com.invenico.maas.claims.dto.request.CreateClaimRequest;
import com.invenico.maas.claims.models.Claim;
import com.invenico.maas.claims.models.ClaimTariff;
import com.invenico.maas.claims.repository.ClaimRepository;
import com.invenico.maas.claims.service.ClaimService;
import com.invenico.maas.commons.service.ReadBaseServiceImpl;
import com.invenico.maas.members.model.Dependent;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.Plan;
import com.invenico.maas.members.service.DependentService;
import com.invenico.maas.members.service.MemberService;
import com.invenico.maas.members.service.ServiceProviderService;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

import static com.invenico.maas.commons.BeanValidator.validate;
import static com.invenico.maas.members.enums.Relationship.SELF;

@Service
public class ClaimServiceImpl extends ReadBaseServiceImpl<Claim> implements ClaimService {

    private final ClaimRepository claimRepository;

    private final ServiceProviderService serviceProviderService;

    private final MemberService memberService;

    private final DependentService dependentService;

    public ClaimServiceImpl(ClaimRepository claimRepository, ServiceProviderService serviceProviderService,
                            MemberService memberService, DependentService dependentService) {
        super(claimRepository);
        this.claimRepository = claimRepository;
        this.serviceProviderService = serviceProviderService;
        this.memberService = memberService;
        this.dependentService = dependentService;
    }

    @Override
    public Claim createClaim(CreateClaimRequest request) {
        validate(request);

        val serviceProvider = serviceProviderService.findById(request.getServiceProviderId());

        Plan plan = null;

        if (SELF == request.getRelationship()) {
            Member member = memberService.findMemberByMemberNumber(request.getMembershipNumber());
            plan = member.getPlan();
        } else {
            Dependent dependent = dependentService.findDependentByMemberNumber(request.getMembershipNumber());
            plan = dependent.getPlan();
        }

        //TODO validate claim waiting period and benefits
        Claim claim = new Claim();
        claim.setDateReceived(request.getDateReceived());
        claim.setDateOfTreatment(request.getDateOfTreatment());
        claim.setMembershipNumber(request.getMembershipNumber());
        claim.setDocumentNumber(request.getDocumentNumber());
        claim.setServiceProvider(serviceProvider);

        val tariffs = request.getTariffs()
                .stream()
                .map(ClaimTariff::fromRequest)
                .collect(Collectors.toSet());

        claim.setClaimTariffs(tariffs);
        return claimRepository.save(claim);
    }

    @Override
    public Page<Claim> findAllClaimsByServiceProviderId(long serviceProviderId, PageRequest pageRequest) {
        return claimRepository.findAllByServiceProviderId(serviceProviderId, pageRequest);
    }

    @Override
    public Page<Claim> findAllClaimsByDependentId(long dependentId, PageRequest pageRequest) {
        return claimRepository.findAllByDependentId(dependentId, pageRequest);
    }

    @Override
    public Page<Claim> findAllClaimsByMemberId(long memberId, PageRequest pageRequest) {
        return claimRepository.findAllByMemberId(memberId, pageRequest);
    }
}
