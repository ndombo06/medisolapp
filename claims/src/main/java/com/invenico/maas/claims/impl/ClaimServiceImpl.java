package com.invenico.maas.claims.impl;

import static com.invenico.maas.commons.BeanValidator.validate;
import static com.invenico.maas.members.enums.ContributionStatus.PARTIALLY_PAID;
import static com.invenico.maas.members.enums.Relationship.SELF;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

import com.invenico.maas.claims.dto.request.CalculateTariffRewardRequest;
import com.invenico.maas.claims.dto.request.CreateClaimRequest;
import com.invenico.maas.claims.dto.request.CreateTariffRequest;
import com.invenico.maas.claims.models.Claim;
import com.invenico.maas.claims.models.ClaimProcessResult;
import com.invenico.maas.claims.models.ClaimTariff;
import com.invenico.maas.claims.repository.ClaimRepository;
import com.invenico.maas.claims.service.ClaimService;
import com.invenico.maas.commons.service.ReadBaseServiceImpl;
import com.invenico.maas.members.model.Allocation;
import com.invenico.maas.members.model.Benefit;
import com.invenico.maas.members.model.Dependent;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.MemberWaitingPeriod;
import com.invenico.maas.members.model.Plan;
import com.invenico.maas.members.model.Tariff;
import com.invenico.maas.members.repository.MemberWaitingPeriodRepository;
import com.invenico.maas.members.service.DependentService;
import com.invenico.maas.members.service.MemberService;
import com.invenico.maas.members.service.PlanService;
import com.invenico.maas.members.service.ServiceProviderService;
import com.invenico.maas.members.service.TariffsService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class ClaimServiceImpl extends ReadBaseServiceImpl<Claim> implements ClaimService {

    private final ClaimRepository claimRepository;

    private final ServiceProviderService serviceProviderService;

    private final MemberService memberService;

    private final DependentService dependentService;

    private final TariffsService tariffsService;

    private final PlanService planService;

    private final MemberWaitingPeriodRepository memberWaitingPeriodRepository;

    public ClaimServiceImpl(ClaimRepository claimRepository, ServiceProviderService serviceProviderService,
                            MemberService memberService, DependentService dependentService,
                            TariffsService tariffsService, PlanService planService, MemberWaitingPeriodRepository memberWaitingPeriodRepository) {
        super(claimRepository);
        this.claimRepository = claimRepository;
        this.serviceProviderService = serviceProviderService;
        this.memberService = memberService;
        this.dependentService = dependentService;
        this.tariffsService = tariffsService;
        this.planService = planService;
        this.memberWaitingPeriodRepository = memberWaitingPeriodRepository;
    }

    @Override
    public Claim createClaim(CreateClaimRequest request) {
        validate(request);

        val serviceProvider = serviceProviderService.findById(request.getServiceProviderId());

        Plan plan;
        List<MemberWaitingPeriod> waitingPeriods;

        if (SELF == request.getRelationship()) {
            Member member = memberService.findMemberByMemberNumber(request.getMembershipNumber());

            //Validate allocation
            validateMemberAllocation(member);

            plan = member.getPlan();

            waitingPeriods = memberWaitingPeriodRepository.findAllByMemberId(member.getId());

        } else {
            Dependent dependent = dependentService.findDependentByMemberNumber(request.getMembershipNumber());

            Member member = dependent.getMember();

            //Validate allocation
            validateMemberAllocation(member);

            plan = dependent.getPlan();

            waitingPeriods = memberWaitingPeriodRepository.findAllByDependentId(dependent.getId());
        }

        //Validate if the tariff code is available in plan benefit and benefit waiting period
        List<Benefit> planBenefits = planService.findAllBenefitByPlanId(plan.getId());

        request.getTariffs()
                .forEach(tariffRequest -> {

                    Tariff tariff = tariffsService.findByTariffCode(tariffRequest.getTariffNo());

                    Benefit tariffBenefit = tariff.getBenefit();

                    //Validate plan benefit
                    validate(!planBenefits.contains(tariffBenefit), "Tariff code " + tariffRequest.getTariffNo() +
                            " is not covered by " + plan.getName() + " plan.");

                    //validate benefit waiting period and benefits
                    validateWaitingPeriod(waitingPeriods, tariffBenefit);
                });
        //TODO validate benefit limits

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

    private static void validateWaitingPeriod(List<MemberWaitingPeriod> waitingPeriods, Benefit tariffBenefit) {
        if (isNull(waitingPeriods)) {
            return;
        }
        for (MemberWaitingPeriod waitingPeriod : waitingPeriods) {
            if (tariffBenefit.equals(waitingPeriod.getBenefit())) {

                validate(LocalDate.now().isBefore(waitingPeriod.getEndDate()), tariffBenefit.getName() +
                        "cannot be processed now, waiting period is ending at "
                        + waitingPeriod.getEndDate());

            }
        }
    }

    private void validateMemberAllocation(Member member) {
        if (nonNull(member.getIndividual())) {
            Allocation allocation = member.getIndividual().getAllocation();

            validateAllocation(allocation);
        }

        if (nonNull(member.getEmployer())) {
            Allocation allocation = member.getEmployer().getAllocation();

            validateAllocation(allocation);
        }
    }

    private void validateAllocation(Allocation allocation) {
        validate(isNull(allocation), "Member has not yet paid for the current month");

        validate(YearMonth.now().isAfter(allocation.getContributionId()), "Member has not yet paid for the current month");

        validate(YearMonth.now().equals(allocation.getContributionId()) &&
                PARTIALLY_PAID == allocation.getContributionStatus(), "Member has not yet paid full amount for the current month");
    }

    private ClaimTariff getClaimTariff(CreateTariffRequest tariffRequest) {

        val claimTariff = ClaimTariff.fromRequest(tariffRequest);

        ClaimProcessResult processResult =
                calculate(tariffRequest.getTariffNo(), tariffRequest.getFeesCharged(), tariffRequest.getQuantity());

        claimTariff.setResult(processResult);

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

    @Override
    public ClaimProcessResult calculate(CalculateTariffRewardRequest tariffRequest) {
        validate(tariffRequest);
        return calculate(tariffRequest.getTariffNo(), tariffRequest.getFeesCharged(), tariffRequest.getQuantity());
    }

    private ClaimProcessResult calculate(String tariffNo, BigDecimal feesCharged, BigDecimal quantity) {
        val tariff = tariffsService.findByTariffCode(tariffNo);

        val feePerTariff = feesCharged.divide(quantity, RoundingMode.HALF_UP);

        val fees = tariff.getFees();

        BigDecimal shortfall;
        BigDecimal reward;

        if (feePerTariff.compareTo(fees) < 0) {
            reward = feePerTariff;
            shortfall = BigDecimal.ZERO;
        } else {
            reward = feePerTariff;
            shortfall = feePerTariff.subtract(fees);
        }

        ClaimProcessResult processResult = new ClaimProcessResult();
        processResult.setReward(reward);
        processResult.setShortfall(shortfall);
        processResult.setReason("");

        return processResult;
    }
}
