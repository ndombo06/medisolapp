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

    boolean existsByIdNumber(String nationalId);

    Page<Member> findAllByHouseholdHeadId(Long memberId, Pageable pageRequest);

    Page<Member> findAllByHouseholdHeadMemberNumber(String memberNumber, Pageable pageRequest);

    boolean existsByIdAndRelationship(Long idNumber, Relationship relationship);

    List<Member> findAllByHouseholdHeadId(Long memberId);

    Page<Member> findAllByAgentUserAndMemberNumber(User user, String memberNumber, Pageable pageRequest);

    Page<Member> findAllByAgentUser(User user, Pageable pageRequest);

    @Query(value = """
                SELECT * FROM member
                WHERE MATCH(member_number, id_number, first_name, mobile_number, surname)
                AGAINST(:search IN NATURAL LANGUAGE MODE)
                LIMIT 100
            """, nativeQuery = true)
    List<Member> findMemberNative(@Param("search") String search);

    @Query(value = "SELECT * FROM member m WHERE m.household_head_id IS NULL and m.relationship = 'SELF'",
            countQuery = "SELECT count(*) FROM member m WHERE m.household_head_id IS NULL and m.relationship = 'SELF'",
            nativeQuery = true)
    Page<Member> findIdsByHouseholdHeadIdIsNullNative(Pageable pageable);

    @Query(value = "SELECT * FROM member m WHERE m.household_head_id IS NULL and m.relationship = 'SELF' and m.service_provider_id =:providerId",
            countQuery = "SELECT count(*) FROM member m WHERE m.household_head_id IS NULL and m.relationship = 'SELF' and m.service_provider_id=:providerId",
            nativeQuery = true)
    Page<Member> findIdsByHouseholdHeadIdIsNullAndServiceProviderId(@Param("providerId") Long serviceProviderId,
                                                                    Pageable pageable);

    @Query(
            value = "SELECT m.* FROM member m " +
                    "INNER JOIN vendor v ON v.member_id = m.id WHERE v.vendor_status = 'ACTIVE'",
            countQuery = "SELECT COUNT(*) FROM member m " +
                    "INNER JOIN vendor v ON v.member_id = m.id WHERE v.vendor_status = 'ACTIVE'",
            nativeQuery = true
    )
    Page<Member> findAllActiveVendors(Pageable pageable);

    @Query(value = "select m from Member m where m.status ='ACTIVE'",
    countQuery = "select count(m.id) from Member m where m.status ='ACTIVE'")
    Page<Member> findAllActiveMembers(Pageable pageRequest);

    boolean existsByMobileNumber(String mobileNumber);

    boolean existsByMemberNumber(String memberNumber);
}
