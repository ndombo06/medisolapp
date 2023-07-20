package com.invenico.maas.members.impl;

import static com.invenico.maas.commons.BeanValidator.validate;
import static com.invenico.maas.members.model.MemberTerminationDetails.fromRequest;

import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.members.dto.request.TerminateDependentMembershipRequest;
import com.invenico.maas.members.dto.request.TerminateGroupMembershipRequest;
import com.invenico.maas.members.dto.request.TerminatePlanMembershipRequest;
import com.invenico.maas.members.enums.MemberStatus;
import com.invenico.maas.members.model.Dependent;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.MemberTerminationDetails;
import com.invenico.maas.members.service.DependentService;
import com.invenico.maas.members.service.MemberService;
import com.invenico.maas.members.service.MembershipTerminationService;
import java.util.List;
import lombok.val;
import org.springframework.stereotype.Service;

@Service
public class MembershipTerminationServiceImpl implements MembershipTerminationService {

  private final MemberService memberService;

  private final DependentService dependentService;

  public MembershipTerminationServiceImpl(MemberService memberService,
      DependentService dependentService) {
    this.memberService = memberService;
    this.dependentService = dependentService;
  }

  @Override
  public void terminateDependentMembership(TerminateDependentMembershipRequest request) {
    validate(request);

    val dependent = dependentService.findDependentByMemberNumber(request.getMemberNumber());

    if (dependent.getMemberStatus() == MemberStatus.TERMINATED) {
      throw new InvalidRequestException("The dependent is already terminated");
    }

    if (dependent.getMemberStatus() == MemberStatus.DECEASED) {
      throw new InvalidRequestException("The dependent is already deceased.");
    }

    val memberTermination = fromRequest(request.getTerminationDate(), request.getDocumentNumber(),
        request.getDocumentNumber());

    dependent.setTerminationDetails(memberTermination);
    dependent.setMemberStatus(MemberStatus.TERMINATED);

    dependentService.save(dependent);
  }

  @Override
  public void terminatePrincipalMembership(TerminateDependentMembershipRequest request) {
    validate(request);

    val member = memberService.findMemberByMemberNumber(request.getMemberNumber());

    if (member.getStatus() == MemberStatus.TERMINATED) {
      throw new InvalidRequestException("The member is already terminated");
    }

    if (member.getStatus() == MemberStatus.DECEASED) {
      throw new InvalidRequestException("The member is already deceased.");
    }

    val memberTermination = fromRequest(request.getTerminationDate(),
        request.getDocumentNumber(), request.getDocumentNumber());

    member.setTerminationDetails(memberTermination);
    member.setStatus(MemberStatus.TERMINATED);

    memberService.save(member);

    val dependents = dependentService.findAllDependentsByMemberId(member.getId());

    terminateDependentMembership(dependents, memberTermination);
  }

  @Override
  public void terminateMembershipByGroup(TerminateGroupMembershipRequest request) {
    validate(request);

    val members = memberService.findAllMembersByEmployerId(request.getEmployerId());

    val memberTermination = fromRequest(request.getTerminationDate(),
        request.getDocumentNumber(), request.getDocumentNumber());

    terminateMembership(members, memberTermination);

    members.forEach(member -> {
      val dependents = dependentService.findAllDependentsByMemberId(member.getId());

      terminateDependentMembership(dependents, memberTermination);
    });
  }

  @Override
  public void terminateMembershipByPlan(TerminatePlanMembershipRequest request) {
    validate(request);

    val dependents = dependentService.findAllDependentsByPlanId(request.getPlanId());

    val members = memberService.findAllMembersByPlanId(request.getPlanId());

    val memberTermination = fromRequest(request.getTerminationDate(),
        request.getDocumentNumber(), request.getDocumentNumber());

    terminateDependentMembership(dependents, memberTermination);

    terminateMembership(members, memberTermination);
  }

  private void terminateMembership(List<Member> members,
      MemberTerminationDetails memberTermination) {
    val memberList = members.stream()
        .filter(member -> member.getStatus() != MemberStatus.TERMINATED
            && member.getStatus() != MemberStatus.DECEASED)
        .peek(dependent -> {
          dependent.setTerminationDetails(memberTermination);
          dependent.setStatus(MemberStatus.TERMINATED);
        }).toList();
    memberService.saveAll(memberList);
  }

  private void terminateDependentMembership(List<Dependent> dependents,
      MemberTerminationDetails memberTermination) {
    val dependentList = dependents.stream()
        .filter(dependent -> dependent.getMemberStatus() != MemberStatus.TERMINATED
            && dependent.getMemberStatus() != MemberStatus.DECEASED)
        .peek(dependent -> {
          dependent.setTerminationDetails(memberTermination);
          dependent.setMemberStatus(MemberStatus.TERMINATED);
        }).toList();
    dependentService.saveAll(dependentList);
  }
}
