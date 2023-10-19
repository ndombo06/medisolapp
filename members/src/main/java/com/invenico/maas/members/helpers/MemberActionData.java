package com.invenico.maas.members.helpers;

import static com.invenico.maas.commons.BeanValidator.validate;
import static com.invenico.maas.members.enums.ClaimStatus.PENDING;
import static com.invenico.maas.members.enums.ClaimStatus.PROCESSED;
import static com.invenico.maas.members.enums.ClaimStatus.RESERVED;
import static com.invenico.maas.members.enums.ContributionStatus.PARTIALLY_PAID;
import static com.invenico.maas.members.enums.Relationship.SELF;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

import com.invenico.maas.members.dto.request.CreateClaimRequest;
import com.invenico.maas.members.enums.ClaimStatus;
import com.invenico.maas.members.enums.Relationship;
import com.invenico.maas.members.model.Allocation;
import com.invenico.maas.members.model.Dependent;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.MemberWaitingPeriod;
import com.invenico.maas.members.model.Plan;
import com.invenico.maas.members.model.SystemSettings;
import com.invenico.maas.members.repository.MemberWaitingPeriodRepository;
import com.invenico.maas.members.service.DependentService;
import com.invenico.maas.members.service.MemberService;
import java.time.YearMonth;
import java.util.List;


public class MemberActionData {

  private final Member member;

  private Dependent dependent;

  private final Relationship relationship;

  private final Plan plan;

  private final List<MemberWaitingPeriod> waitingPeriods;

  private Allocation allocation;

  public MemberActionData(CreateClaimRequest request, MemberService memberService,
      MemberWaitingPeriodRepository memberWaitingPeriodRepository,
      DependentService dependentService) {

    if (SELF == request.getRelationship()) {
      Member member = memberService.findMemberByMemberNumber(request.getMembershipNumber());
      this.member = member;

      this.plan = member.getPlan();

      this.waitingPeriods = memberWaitingPeriodRepository.findAllByMemberId(member.getId());

    } else {
      Dependent dependent = dependentService.findDependentByMemberNumber(
          request.getMembershipNumber());

      this.member = dependent.getMember();
      this.dependent = dependent;

      plan = dependent.getPlan();

      waitingPeriods = memberWaitingPeriodRepository.findAllByDependentId(dependent.getId());
    }

    this.relationship = request.getRelationship();
    this.setAllocation();
  }

  public void setAllocation() {
    if (nonNull(member.getIndividual())) {
      allocation = member.getIndividual().getAllocation();
    }

    if (nonNull(member.getEmployer())) {
      allocation = member.getEmployer().getAllocation();
    }
  }

  public ClaimStatus validateMemberAllocation(SystemSettings systemSettings,
      CreateClaimRequest request) {
    validate(isNull(allocation), "Member has not yet paid for the current month");

    //Reserve claim if there is no allocation basing on system settings
    if (nonNull(member.getEmployer())) {
      if (YearMonth.now().isAfter(allocation.getContributionId()) &&
          systemSettings.isReserveClaimsForUnpaidCorporateMembers()) {
        return PENDING;
      }

      if (YearMonth.now().equals(allocation.getContributionId()) &&
          PARTIALLY_PAID == allocation.getContributionStatus() &&
          systemSettings.isReserveClaimsForUnpaidCorporateMembers()) {
        return PENDING;
      }
    }

    if (nonNull(member.getIndividual())) {
      if (YearMonth.now().isAfter(allocation.getContributionId()) &&
          systemSettings.isReserveClaimsForUnpaidIndividualMembers()) {
        return PENDING;
      }

      if (YearMonth.now().equals(allocation.getContributionId()) &&
          PARTIALLY_PAID == allocation.getContributionStatus() &&
          systemSettings.isReserveClaimsForUnpaidIndividualMembers()) {
        return PENDING;
      }
    }

    validate(YearMonth.now().isAfter(allocation.getContributionId()),
        "Member has not yet paid for the current month");

    validate(YearMonth.now().equals(allocation.getContributionId()) &&
            PARTIALLY_PAID == allocation.getContributionStatus(),
        "Member has not yet paid full amount for the current month");

    return request.isBook() ? RESERVED : PROCESSED;
  }

  public Member getMember() {
    return member;
  }

  public Dependent getDependent() {
    return dependent;
  }

  public void setDependent(Dependent dependent) {
    this.dependent = dependent;
  }

  public Relationship getRelationship() {
    return relationship;
  }

  public Plan getPlan() {
    return plan;
  }

  public List<MemberWaitingPeriod> getWaitingPeriods() {
    return waitingPeriods;
  }

}
