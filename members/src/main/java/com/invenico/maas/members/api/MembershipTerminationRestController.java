package com.invenico.maas.members.api;


import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.members.dto.request.TerminateDependentMembershipRequest;
import com.invenico.maas.members.dto.request.TerminateGroupMembershipRequest;
import com.invenico.maas.members.dto.request.TerminatePlanMembershipRequest;
import com.invenico.maas.members.service.MembershipTerminationService;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/members/terminations")
public class MembershipTerminationRestController {

  private final MembershipTerminationService membershipTerminationService;

  public MembershipTerminationRestController(
      MembershipTerminationService membershipTerminationService) {
    this.membershipTerminationService = membershipTerminationService;
  }

  @PutMapping("/dependent")
  public GenericResponse terminateDependentMembership(
      @RequestBody TerminateDependentMembershipRequest request) {
    membershipTerminationService.terminateDependentMembership(request);
    return new GenericResponse("Dependent membership successfully terminated");
  }

  @PutMapping("/principal-member")
  public GenericResponse terminatePrincipalMembership(
      @RequestBody TerminateDependentMembershipRequest request) {
    membershipTerminationService.terminatePrincipalMembership(request);
    return new GenericResponse("Membership successfully terminated");
  }

  @PutMapping("/group")
  public GenericResponse terminateMembershipByGroup(
      @RequestBody TerminateGroupMembershipRequest request) {
    membershipTerminationService.terminateMembershipByGroup(request);
    return new GenericResponse("Membership successfully terminated");
  }

  @PutMapping("/plan")
  public GenericResponse terminateMembershipByPlan(
      @RequestBody TerminatePlanMembershipRequest request) {
    membershipTerminationService.terminateMembershipByPlan(request);
    return new GenericResponse("Membership successfully terminated");
  }

  //TODO Undo termination.

}
