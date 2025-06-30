package com.invenico.maas.members.impl;

import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.members.dto.request.TerminateMembershipRequest;
import com.invenico.maas.members.dto.request.TerminatePlanMembershipRequest;
import com.invenico.maas.members.enums.MemberStatus;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.MemberTerminationDetails;
import com.invenico.maas.members.service.MemberService;
import com.invenico.maas.members.service.MembershipTerminationService;
import lombok.RequiredArgsConstructor;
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

        final Member member = memberService.findMemberByMemberNumber(request.getMemberNumber());

        if (member.getStatus() == MemberStatus.TERMINATED || member.getStatus() == MemberStatus.DECEASED) {
            throw new InvalidRequestException("The member is already " + member.getStatus().name().toLowerCase() + ".");
        }

        final MemberTerminationDetails terminationDetails = fromRequest(
                request.getTerminationDate(), request.getDocumentNumber());

        member.setTerminationDetails(terminationDetails);
        member.setStatus(MemberStatus.TERMINATED);

        memberService.save(member);
    }

    @Override
    public void terminateMembershipByPlan(TerminatePlanMembershipRequest request) {
        validate(request);

        final List<Member> members = memberService.findAllMembersByPlanId(request.getPlanId());
        if (members.isEmpty()) {
            throw new RecordNotFoundException("No members found for the specified plan.");
        }

        final MemberTerminationDetails terminationDetails = fromRequest(
                request.getTerminationDate(), request.getReasonForTermination());

        terminateMembership(members, terminationDetails);
    }

    private void terminateMembership(final List<Member> members,
                                     final MemberTerminationDetails terminationDetails) {
        final List<Member> updatedMembers = members.stream()
                .filter(member -> member.getStatus() != MemberStatus.TERMINATED &&
                        member.getStatus() != MemberStatus.DECEASED)
                .peek(member -> {
                    member.setTerminationDetails(terminationDetails);
                    member.setStatus(MemberStatus.TERMINATED);
                }).toList();

        memberService.saveAll(updatedMembers);
    }

}
