package com.invenico.maas.members.api;


import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.members.dto.request.TerminateMembershipRequest;
import com.invenico.maas.members.dto.request.TerminatePlanMembershipRequest;
import com.invenico.maas.members.service.MembershipTerminationService;
import org.springframework.security.access.prepost.PreAuthorize;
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

    @PutMapping("/principal-member")
    @PreAuthorize("hasAnyAuthority('TERMINATE_MEMBER','MEMBER', 'VENDOR', 'SUPER_ADMIN', 'ADMIN', 'SERVICE_PROVIDER', 'AGENT')")
    @Audit(resource = "Member Termination", action = "Terminate Principal Membership", actionType = ActionType.UPDATE)
    public GenericResponse terminatePrincipalMembership(
            @RequestBody TerminateMembershipRequest request) {
        membershipTerminationService.terminatePrincipalMembership(request);
        return new GenericResponse("Membership successfully terminated");
    }

    @PutMapping("/plan")
    @PreAuthorize("hasAnyAuthority('TERMINATE_MEMBER', 'SUPER_ADMIN', 'ADMIN', 'SERVICE_PROVIDER', 'AGENT')")
    @Audit(resource = "Member Termination", action = "Terminate Membership", actionType = ActionType.UPDATE)
    public GenericResponse terminateMembershipByPlan(
            @RequestBody TerminatePlanMembershipRequest request) {
        membershipTerminationService.terminateMembershipByPlan(request);
        return new GenericResponse("Membership successfully terminated");
    }

}
