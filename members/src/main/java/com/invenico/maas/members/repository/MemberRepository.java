package com.invenico.maas.members.repository;

import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.members.enums.Relationship;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.usermanager.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    @Query(
            value = """
        SELECT * FROM member
        WHERE LOWER(member_number) LIKE LOWER(CONCAT('%', :memberNumber, '%'))
           OR LOWER(id_number) LIKE LOWER(CONCAT('%', :idNumber, '%'))
           OR LOWER(first_name) LIKE LOWER(CONCAT('%', :firstName, '%'))
           OR LOWER(mobile_number) LIKE LOWER(CONCAT('%', :mobileNumber, '%'))
           OR LOWER(surname) LIKE LOWER(CONCAT('%', :surname, '%'))
        """,
            nativeQuery = true
    )
    List<Member> findMemberNative(
            @Param("memberNumber") String memberNumber,
            @Param("idNumber") String idNumber,
            @Param("firstName") String firstName,
            @Param("mobileNumber") String mobileNumber,
            @Param("surname") String surname
    );

    @Query(value = """
                SELECT * FROM member
                WHERE MATCH(member_number, id_number, first_name, mobile_number, surname)
                AGAINST(:search IN NATURAL LANGUAGE MODE)
                LIMIT 100
            """, nativeQuery = true)
    List<Member> findMemberNative(@Param("search") String search);

    Page<Member> findAllByRelationship(Relationship relationship, Pageable pageRequest);
}
