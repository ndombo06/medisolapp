package com.invenico.maas.members.service;

import com.invenico.maas.members.dto.request.TerminateDependentMembershipRequest;
import com.invenico.maas.members.dto.request.TerminateGroupMembershipRequest;
import com.invenico.maas.members.dto.request.TerminatePlanMembershipRequest;

public interface MembershipTerminationService {

  void terminateDependentMembership(TerminateDependentMembershipRequest request);

  void terminatePrincipalMembership(TerminateDependentMembershipRequest request);

  void terminateMembershipByGroup(TerminateGroupMembershipRequest request);

  void terminateMembershipByPlan(TerminatePlanMembershipRequest request);
}
