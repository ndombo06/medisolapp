package com.invenico.maas.members.repository;

import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.members.dto.response.MemberDashboardStatsDTO;
import com.invenico.maas.members.enums.MemberStatus;
import com.invenico.maas.members.enums.Relationship;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.usermanager.model.User;
import jakarta.persistence.QueryHint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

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

    @Query(value = "SELECT * FROM member m WHERE m.household_head_id IS NULL and m.relationship = 'SELF' order by m.created_date desc",
            countQuery = "SELECT count(*) FROM member m WHERE m.household_head_id IS NULL and m.relationship = 'SELF'",
            nativeQuery = true)
    Page<Member> findIdsByHouseholdHeadIdIsNullNative(Pageable pageable);

    @Query(value = "SELECT * FROM member m WHERE m.household_head_id IS NULL and m.relationship = 'SELF' and m.service_provider_id =:providerId order by m.created_date desc",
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
    Page<Member> findAllActiveSmes(Pageable pageable);

    @Query(
            value = "SELECT m.* FROM member m " +
                    "INNER JOIN vendor v ON v.member_id = m.id " +
                    "WHERE v.vendor_status = 'ACTIVE'",
            nativeQuery = true
    )
    @QueryHints(@QueryHint(name = org.hibernate.jpa.AvailableHints.HINT_FETCH_SIZE, value = "100"))
    Stream<Member> streamAllActiveSmes();

    @Query(value = "select m from Member m where m.status ='ACTIVE'",
            countQuery = "select count(m.id) from Member m where m.status ='ACTIVE'")
    Page<Member> findAllActiveMembers(Pageable pageRequest);

    @QueryHints(@QueryHint(name = org.hibernate.jpa.AvailableHints.HINT_FETCH_SIZE, value = "100"))
    @Query("select m from Member m where m.status = 'ACTIVE'")
    Stream<Member> streamAllActiveMembers();

    boolean existsByMobileNumber(String mobileNumber);

    boolean existsByMemberNumber(String memberNumber);

    @Query("SELECT COUNT(m.id) FROM Member m where m.householdHead is null and m.relationship ='SELF'")
    long countAll();

    @Query(value = "select m.id from member m where m.member_number=:memberNumber", nativeQuery = true)
    Long findMemberIdByMemberNumber(@Param("memberNumber") String memberNumber);

    @Query(value = "SELECT COUNT(m.id) FROM member m WHERE m.household_head_id IS NULL and m.relationship = 'SELF' and m.service_provider_id = :providerId", nativeQuery = true)
    long countByProvider(@Param("providerId") Long providerId);

    @Query(value = "SELECT COUNT(m.id) FROM member m WHERE m.household_head_id IS NULL and m.relationship = 'SELF' and m.service_provider_id = :providerId AND m.status = 'ACTIVE'", nativeQuery = true)
    long countActiveByProvider(@Param("providerId") Long providerId);

    @Query(value = """
            SELECT
                COALESCE(d.dependants, 0) AS numberOfDependants,
                COALESCE(v.visits, 0) AS numberOfVisits,
                COALESCE(i.pending_invoices, 0) AS pendingInvoices
            FROM
                (SELECT COUNT(*) AS dependants
                 FROM member
                 WHERE household_head_id = :memberId) d
            CROSS JOIN
                (SELECT remaining_visits AS visits
                 FROM member
                 WHERE id = :memberId) v
            CROSS JOIN
                (SELECT COUNT(*) AS pending_invoices
                 FROM invoice
                 WHERE member_id = :memberId
                   AND status in ('PAYMENT_FAILED', 'UNPAID')) i
            """, nativeQuery = true)
    MemberDashboardStatsDTO getMemberDashboardStats(@Param("memberId") Long memberId);

    @Query(value = "select m.status from Member m where m.memberNumber=:memberNumber")
    MemberStatus findMemberStatus(@Param("memberNumber") String memberNumber);

    @Query("SELECT m FROM Member m " +
            "WHERE m.cashFuneralCover.acceptanceDate BETWEEN :startDate AND :endDate " +
            "AND (:status IS NULL OR m.cashFuneralCover.funeralCoverStatus = :status)" +
            "order by m.cashFuneralCover.acceptanceDate desc ")
    Page<Member> findAllByFuneralCoverAcceptanceDateAndStatus(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("status") MemberStatus status,
            Pageable pageable);

    @Query(
            value = "SELECT * FROM member m " +
                    "WHERE m.funeral_cover_status IN ('WAITING_PERIOD', 'ACTIVE')",
            nativeQuery = true
    )
    @QueryHints(@QueryHint(name = org.hibernate.jpa.AvailableHints.HINT_FETCH_SIZE, value = "100"))
    Stream<Member> streamEnrolledFuneralCoverMembers();

    @Query(value = "SELECT * FROM member m " +
            "WHERE m.funeral_cover_status in ('WAITING_PERIOD', 'ACTIVE')", nativeQuery = true)
    Page<Member> findEnrolledFuneralCoverMembers(Pageable pageRequest);

    @QueryHints(@QueryHint(name = org.hibernate.jpa.AvailableHints.HINT_FETCH_SIZE, value = "100"))
    @Query("SELECT m FROM Member m")
    Stream<Member> streamAll();

}
