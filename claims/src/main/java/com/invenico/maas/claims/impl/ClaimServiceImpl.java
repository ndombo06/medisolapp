package com.invenico.maas.claims.impl;

import static com.invenico.maas.claims.enums.ClaimStatus.PROCESSED;
import static com.invenico.maas.claims.enums.ClaimStatus.RESERVED;
import static com.invenico.maas.commons.BeanValidator.validate;
import static java.util.Objects.isNull;

import com.invenico.maas.claims.dto.request.CalculateTariffRewardRequest;
import com.invenico.maas.claims.enums.ClaimStatus;
import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.members.dto.request.CreateClaimRequest;
import com.invenico.maas.claims.dto.request.CreateTariffRequest;
import com.invenico.maas.claims.models.Claim;
import com.invenico.maas.claims.models.ClaimProcessResult;
import com.invenico.maas.claims.models.ClaimTariff;
import com.invenico.maas.claims.repository.ClaimRepository;
import com.invenico.maas.claims.service.ClaimService;
import com.invenico.maas.commons.service.ReadBaseServiceImpl;
import com.invenico.maas.members.helpers.MemberActionData;
import com.invenico.maas.members.model.Benefit;
import com.invenico.maas.members.model.MemberWaitingPeriod;
import com.invenico.maas.members.model.Plan;
import com.invenico.maas.members.model.PlanBenefit;
import com.invenico.maas.members.model.SystemSettings;
import com.invenico.maas.members.model.Tariff;
import com.invenico.maas.members.repository.MemberWaitingPeriodRepository;
import com.invenico.maas.members.service.DependentService;
import com.invenico.maas.members.service.MemberService;
import com.invenico.maas.members.service.PlanService;
import com.invenico.maas.members.service.ServiceProviderService;
import com.invenico.maas.members.service.SystemSettingsService;
import com.invenico.maas.members.service.TariffsService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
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

    private final SystemSettingsService systemSettingsService;

    public ClaimServiceImpl(ClaimRepository claimRepository, ServiceProviderService serviceProviderService,
                            MemberService memberService, DependentService dependentService,
                            TariffsService tariffsService, PlanService planService,
                            MemberWaitingPeriodRepository memberWaitingPeriodRepository,
                            SystemSettingsService systemSettingsService) {
        super(claimRepository);
        this.claimRepository = claimRepository;
        this.serviceProviderService = serviceProviderService;
        this.memberService = memberService;
        this.dependentService = dependentService;
        this.tariffsService = tariffsService;
        this.planService = planService;
        this.memberWaitingPeriodRepository = memberWaitingPeriodRepository;
        this.systemSettingsService = systemSettingsService;
    }

    @Override
    public Claim createClaim(CreateClaimRequest request) {
        validate(request);

        val serviceProvider = serviceProviderService.findById(request.getServiceProviderId());

        SystemSettings systemSettings = systemSettingsService.findSettings(null);

        MemberActionData memberActionData = new MemberActionData(request, memberService,
            memberWaitingPeriodRepository, dependentService);

        //validate member allocation
        ClaimStatus status = memberActionData.validateMemberAllocation(systemSettings, request);

        Plan plan = memberActionData.getPlan();

        //Validate if the tariff code is available in plan benefit and benefit waiting period
        List<PlanBenefit> planBenefits = planService.findAllPlanBenefitByPlanId(plan.getId());
        List<Benefit> benefits = planBenefits.stream()
            .map(planBenefit -> planBenefit.getId().getBenefit())
            .toList();

        request.getTariffs()
            .forEach(tariffRequest -> {

                Tariff tariff = tariffsService.findByTariffCode(tariffRequest.getTariffNo());

                Benefit tariffBenefit = tariff.getBenefit();

                //Validate plan benefit
                validate(!benefits.contains(tariffBenefit),
                    "Tariff code " + tariffRequest.getTariffNo() +
                        " is not covered by " + plan.getName() + " plan.");

                //validate benefit waiting period
                validateWaitingPeriod(memberActionData.getWaitingPeriods(), tariffBenefit);

                //TODO validate benefit limits
//                validateBenefitLimits(tariffBenefit);
            });

        Claim claim = new Claim();
        claim.setDateReceived(request.getDateReceived());
        claim.setDateOfTreatment(request.getDateOfTreatment());
        claim.setMembershipNumber(request.getMembershipNumber());
        claim.setDocumentNumber(request.getDocumentNumber());
        claim.setServiceProvider(serviceProvider);
        claim.setStatus(status);

        val tariffs = request.getTariffs()
                .stream()
                .map(this::getClaimTariff)
                .collect(Collectors.toSet());

        claim.setClaimTariffs(tariffs);

        return claimRepository.save(claim);
    }

    private void validateBenefitLimits(PlanBenefit planBenefit, SystemSettings systemSettings) {

      BigDecimal totalBenefitAmount = BigDecimal.ZERO;
      BigDecimal totalGlobalAmount = BigDecimal.ZERO;

      if (totalBenefitAmount.compareTo(planBenefit.getBenefitLimit()) > 0) {
        throw new InvalidRequestException(planBenefit.getId().getBenefit().getName() + " benefits exceed yearly limit");
      }

      if (totalBenefitAmount.compareTo(planBenefit.getId().getPlan().getGlobalLimit()) > 0) {
        throw new InvalidRequestException("");
      }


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
