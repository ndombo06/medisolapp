package com.invenico.maas.members.impl;

import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.members.dto.request.TerminateMembershipRequest;
import com.invenico.maas.members.dto.request.TerminatePlanMembershipRequest;
import com.invenico.maas.members.enums.MemberStatus;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.MemberTerminationDetails;
import com.invenico.maas.members.service.MemberService;
import com.invenico.maas.members.service.MembershipTerminationService;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.invenico.maas.commons.BeanValidator.validate;
import static com.invenico.maas.members.model.MemberTerminationDetails.fromRequest;

@Service
@RequiredArgsConstructor
public class MembershipTerminationServiceImpl implements MembershipTerminationService {

    private final MemberService memberService;

    @Override
    public void terminatePrincipalMembership(TerminateMembershipRequest request) {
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

    }

    @Override
    public void terminateMembershipByPlan(TerminatePlanMembershipRequest request) {
        validate(request);

        val members = memberService.findAllMembersByPlanId(request.getPlanId());

        val memberTermination = fromRequest(request.getTerminationDate(),
                request.getDocumentNumber(), request.getDocumentNumber());

        terminateMembership(members, memberTermination);
    }

    private void terminateMembership(List<Member> members,
                                     MemberTerminationDetails memberTermination) {
        val memberList = members.stream()
                .filter(member -> member.getStatus() != MemberStatus.TERMINATED
                        && member.getStatus() != MemberStatus.DECEASED)
                .peek(member -> {
                    member.setTerminationDetails(memberTermination);
                    member.setStatus(MemberStatus.TERMINATED);
                }).toList();
        memberService.saveAll(memberList);
    }

}
