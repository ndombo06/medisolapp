package com.invenico.maas.members.service;

import com.invenico.maas.commons.service.ReadBaseService;
import com.invenico.maas.members.dto.request.CreateMemberRequest;
import com.invenico.maas.members.dto.request.UpdateStatusRequest;
import com.invenico.maas.members.dto.response.MemberProfileResponse;
import com.invenico.maas.members.dto.response.MemberWaitingPeriodResponse;
import com.invenico.maas.members.model.Member;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

public interface MemberService extends ReadBaseService<Member> {
    Member save(Member member);

    Member updateMemberStatus(UpdateStatusRequest request);

    Member updateMember(CreateMemberRequest request);

    Page<Member> findAllMembersByPlanId(PageRequest pageRequest, long planId, String searchQuery);

    Member findMemberByMemberNumber(String memberNumber);

    List<Member> findAllMembersByPlanId(Long planId);

    void saveAll(List<Member> memberList);

    List<MemberWaitingPeriodResponse> findBenefitsWaitingPeriods(Long memberId);

    Member createMember(CreateMemberRequest request);

    MemberProfileResponse findMemberProfile();

    MemberProfileResponse searchMember(String memberNumber);

    Page<MemberProfileResponse> findMembersByServiceProvider(PageRequest pageRequest, String memberNumber);

    Page<MemberProfileResponse> findAllDependentsByMemberId(PageRequest pageRequest, Long memberId);

    Page<MemberProfileResponse> findAllDependentsByMemberProfile(PageRequest pageRequest);
}
