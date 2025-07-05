package com.invenico.maas.members.repository;

import com.invenico.maas.members.model.ClinicVisit;
import com.invenico.maas.members.model.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface ClinicVisitRepository extends JpaRepository<ClinicVisit, String> {
    Page<ClinicVisit> findByMemberId(Long memberId, Pageable pageable);

    Page<ClinicVisit> findAllByMemberMemberNumber(String memberNumber, Pageable pageable);

    Page<ClinicVisit> findAllByServiceProviderId(Long serviceProviderId, Pageable pageable);

    Page<ClinicVisit> findAllByServiceProviderIdAndMemberMemberNumber(Long serviceProviderId,
                                                                      String memberNumber, Pageable pageable);

    long countByMemberAndVisitDateTimeBetween(
            Member member,
            LocalDateTime start,
            LocalDateTime end
    );
}