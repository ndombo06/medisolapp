package com.invenico.maas.members.service;

import com.invenico.maas.members.dto.request.TerminateMembershipRequest;
import com.invenico.maas.members.dto.request.TerminatePlanMembershipRequest;

public interface MembershipTerminationService {

  void terminatePrincipalMembership(TerminateMembershipRequest request);

  void terminateMembershipByPlan(TerminatePlanMembershipRequest request);
}
