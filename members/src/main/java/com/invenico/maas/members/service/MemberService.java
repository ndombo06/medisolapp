package com.invenico.maas.members.service;

import com.invenico.maas.commons.service.ReadBaseService;
import com.invenico.maas.members.dto.request.CreateIndividualMemberRequest;
import com.invenico.maas.members.dto.request.CreateMemberRequest;
import com.invenico.maas.members.dto.request.UpdateStatusRequest;
import com.invenico.maas.members.dto.response.MemberWaitingPeriodResponse;
import com.invenico.maas.members.model.Member;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

public interface MemberService extends ReadBaseService<Member> {
    Member save(Member member);

    Member createCorporateMember(CreateMemberRequest request);

    Member createIndividualMember(CreateIndividualMemberRequest request);

    Member updateMemberStatus(UpdateStatusRequest request);

    Member updateMember(CreateMemberRequest request);

    Page<Member> findAllMembersByEmployerId(PageRequest pageRequest, long employerId, String searchQuery);

    Page<Member> findAllMembersByPlanId(PageRequest pageRequest, long planId, String searchQuery);

    Member findMemberByMemberNumber(String memberNumber);

    List<Member> findAllMembersByEmployerId(Long id);

    List<Member> findAllMembersByPlanId(Long planId);

    void saveAll(List<Member> memberList);

    Member findByIndividualId(Long individualId);

    List<MemberWaitingPeriodResponse> findBenefitsWaitingPeriods(Long memberId);
}
