package com.invenico.maas.members.api;


import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.members.dto.request.TerminateMembershipRequest;
import com.invenico.maas.members.dto.request.TerminatePlanMembershipRequest;
import com.invenico.maas.members.service.MembershipTerminationService;
import com.invenico.maas.usermanager.permissions.CanTerminateMember;
import com.invenico.maas.usermanager.permissions.CanTerminateMemberByPlan;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/members/terminations")
@RequiredArgsConstructor
public class MembershipTerminationRestController {

    private final MembershipTerminationService membershipTerminationService;

    @PutMapping("/principal-member")
    @CanTerminateMember
    @Audit(resource = "Member Termination", action = "Terminate Principal Membership", actionType = ActionType.UPDATE)
    public GenericResponse terminatePrincipalMembership(@RequestBody TerminateMembershipRequest request) {
        membershipTerminationService.terminatePrincipalMembership(request);
        return new GenericResponse("Membership successfully terminated");
    }

    @PutMapping("/plan")
    @CanTerminateMemberByPlan
    @Audit(resource = "Member Termination", action = "Terminate Membership", actionType = ActionType.UPDATE)
    public GenericResponse terminateMembershipByPlan(@RequestBody TerminatePlanMembershipRequest request) {
        membershipTerminationService.terminateMembershipByPlan(request);
        return new GenericResponse("Membership successfully terminated");
    }
}