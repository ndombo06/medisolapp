package com.invenico.maas.members.repository;

import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.members.enums.Relationship;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.usermanager.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends BaseRepository<Member> {

    Optional<Member> findByMemberNumber(String memberNumber);

    List<Member> findAllByPlanId(Long planId);

    Page<Member> findAllByServiceProviderId(Long serviceProviderId, Pageable pageRequest);

    Page<Member> findAllByServiceProviderIdAndMemberNumber(Long serviceProviderId, String memberNumber,
                                                           Pageable pageRequest);

    boolean existsByIdNumber(String nationalId);

    Page<Member> findAllByHouseholdHeadId(Long memberId, Pageable pageRequest);

    Page<Member> findAllByHouseholdHeadMemberNumber(String memberNumber, Pageable pageRequest);

    boolean existsByIdAndRelationship(Long idNumber, Relationship relationship);

    List<Member> findAllByHouseholdHeadId(Long memberId);

    Page<Member> findAllByHouseholdHeadIdIsNull(Pageable pageRequest);

    Page<Member> findAllByAgentUserAndMemberNumber(User user, String memberNumber, Pageable pageRequest);

    Page<Member> findAllByAgentUser(User user, Pageable pageRequest);
}
