package com.invenico.maas.claims.impl;

import com.invenico.maas.claims.dto.request.CreateClaimRequest;
import com.invenico.maas.claims.dto.request.CreateTariffRequest;
import com.invenico.maas.claims.models.Claim;
import com.invenico.maas.claims.models.ClaimProcessResult;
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
import com.invenico.maas.members.service.TariffsService;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.stream.Collectors;

import static com.invenico.maas.commons.BeanValidator.validate;
import static com.invenico.maas.members.enums.Relationship.SELF;

@Service
public class ClaimServiceImpl extends ReadBaseServiceImpl<Claim> implements ClaimService {

    private final ClaimRepository claimRepository;

    private final ServiceProviderService serviceProviderService;

    private final MemberService memberService;

    private final DependentService dependentService;

    private final TariffsService tariffsService;

    public ClaimServiceImpl(ClaimRepository claimRepository, ServiceProviderService serviceProviderService,
                            MemberService memberService, DependentService dependentService,
                            TariffsService tariffsService) {
        super(claimRepository);
        this.claimRepository = claimRepository;
        this.serviceProviderService = serviceProviderService;
        this.memberService = memberService;
        this.dependentService = dependentService;
        this.tariffsService = tariffsService;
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

        //TODO validate if the tariff code is available in plan benefit

        //TODO validate claim waiting period and benefits

        //TODO validate allocations

        //TODO reserve claim if there is no allocation basing on system settings

        Claim claim = new Claim();
        claim.setDateReceived(request.getDateReceived());
        claim.setDateOfTreatment(request.getDateOfTreatment());
        claim.setMembershipNumber(request.getMembershipNumber());
        claim.setDocumentNumber(request.getDocumentNumber());
        claim.setServiceProvider(serviceProvider);

        val tariffs = request.getTariffs()
                .stream()
                .map(this::getClaimTariff)
                .collect(Collectors.toSet());

        claim.setClaimTariffs(tariffs);

        return claimRepository.save(claim);
    }

    private ClaimTariff getClaimTariff(CreateTariffRequest tariffRequest) {

        val tariff = tariffsService.findByTariffCode(tariffRequest.getTariffNo());

        val feesCharged = tariffRequest.getFeesCharged();
        val fees = tariff.getFees();

        BigDecimal reward;
        BigDecimal shortfall;

        if (feesCharged.compareTo(fees) < 0) {
            reward = feesCharged;
            shortfall = BigDecimal.ZERO;
        } else {
            shortfall = feesCharged.subtract(fees);
            reward = feesCharged;
        }

        val claimTariff = ClaimTariff.fromRequest(tariffRequest);

        ClaimProcessResult processResult = new ClaimProcessResult();
        processResult.setReward(reward);
        processResult.setShortfall(shortfall);
        processResult.setReason("");

        return claimTariff;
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
