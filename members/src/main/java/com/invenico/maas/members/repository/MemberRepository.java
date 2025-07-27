package com.invenico.maas.members.repository;

import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.members.enums.Relationship;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.usermanager.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends BaseRepository<Member> {

    @EntityGraph(attributePaths = {"plan", "serviceProvider", "householdHead"})
    Optional<Member> findByMemberNumber(String memberNumber);

    @EntityGraph(attributePaths = {"plan", "serviceProvider", "householdHead"})
    List<Member> findAllByPlanId(Long planId);

    @EntityGraph(attributePaths = {"plan", "serviceProvider", "householdHead"})
    Page<Member> findAllByServiceProviderId(Long serviceProviderId, Pageable pageRequest);

    @EntityGraph(attributePaths = {"plan", "serviceProvider", "householdHead"})
    Page<Member> findAllByServiceProviderIdAndMemberNumber(Long serviceProviderId, String memberNumber,
                                                           Pageable pageRequest);

    boolean existsByIdNumber(String nationalId);

    @EntityGraph(attributePaths = {"plan", "serviceProvider", "householdHead"})
    Page<Member> findAllByHouseholdHeadId(Long memberId, Pageable pageRequest);

    @EntityGraph(attributePaths = {"plan", "serviceProvider", "householdHead"})
    Page<Member> findAllByHouseholdHeadMemberNumber(String memberNumber, Pageable pageRequest);

    @EntityGraph(attributePaths = {"plan", "serviceProvider", "householdHead"})
    boolean existsByIdAndRelationship(Long idNumber, Relationship relationship);

    @EntityGraph(attributePaths = {"plan", "serviceProvider", "householdHead"})
    List<Member> findAllByHouseholdHeadId(Long memberId);

    @EntityGraph(attributePaths = {"plan", "serviceProvider", "householdHead"})
    Page<Member> findAllByHouseholdHeadIdIsNull(Pageable pageRequest);

    @EntityGraph(attributePaths = {"plan", "serviceProvider", "householdHead"})
    Page<Member> findAllByAgentUserAndMemberNumber(User user, String memberNumber, Pageable pageRequest);

    @EntityGraph(attributePaths = {"plan", "serviceProvider", "householdHead"})
    Page<Member> findAllByAgentUser(User user, Pageable pageRequest);


    @Query(value = """
                SELECT * FROM member
                WHERE MATCH(member_number, id_number, first_name, mobile_number, surname)
                AGAINST(:search IN NATURAL LANGUAGE MODE)
                LIMIT 100
            """, nativeQuery = true)
    List<Member> findMemberNative(@Param("search") String search);

    Page<Member> findAllByRelationship(Relationship relationship, Pageable pageRequest);
}
