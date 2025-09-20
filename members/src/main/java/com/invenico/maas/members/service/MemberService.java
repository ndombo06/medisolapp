package com.invenico.maas.members.service;

import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.members.dto.request.*;
import com.invenico.maas.members.dto.response.MemberProfileResponse;
import com.invenico.maas.members.dto.response.MemberResponse;
import com.invenico.maas.members.enums.MemberStatus;
import com.invenico.maas.members.model.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.util.List;

public interface MemberService {
    Member save(Member member);

    MemberResponse updateMemberStatus(UpdateStatusRequest request);

    MemberResponse updateMember(CreateMemberRequest request);

    Page<MemberResponse> findAllMembersByPlanId(PageRequest pageRequest, long planId, String searchQuery);

    Member findMemberByMemberNumber(String memberNumber);

    List<Member> findAllMembersByPlanId(Long planId);

    void saveAll(List<Member> memberList);

    MemberResponse createMember(CreateMemberRequest request);

    MemberResponse findMemberProfile();

    List<MemberProfileResponse> searchMember(String searchValue);

    Page<MemberResponse> findMembersByServiceProvider(PageRequest pageRequest);

    Page<MemberResponse> findAllDependentsByMemberId(PageRequest pageRequest, Long memberId);

    Page<MemberResponse> findAllDependentsByMemberProfile(PageRequest pageRequest);

    Member findById(long memberId);

    Page<MemberResponse> findAll(PageRequest pageRequest);

    MemberResponse addDependent(CreateDependentRequest request);

    GenericResponse addImages(CreateMemberImagesRequest request);

    GenericResponse uploadImage(UploadMemberImagesRequest request);

    MemberResponse registerAgentMember(RegisterMemberRequest request);

    Page<MemberResponse> findMembersByAgent(PageRequest pageRequest, String memberNumber);

    Member createSmeMember(SmeRequestDto request);

    MemberResponse upgradeToIndividualMember(DependentUpgradeRequest request);

    MemberResponse updateDependent(CreateDependentRequest request);

    Page<Member> findActiveSmes(PageRequest pageRequest);

    Page<Member> findAllActiveMembers(PageRequest pageRequest);

    MemberStatus findMemberStatus(String memberNumber);

    MemberResponse acceptCover(Long memberId);

    Page<MemberResponse> getMembersWithFuneralCoverByDateRange(LocalDate startDate, LocalDate endDate,
                                                               MemberStatus status,
                                                               int page, int size);

    Page<Member> findEnrolledFuneralCoverMembers(PageRequest pageRequest);
}
