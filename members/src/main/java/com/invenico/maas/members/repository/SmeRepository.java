package com.invenico.maas.members.repository;

import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.SmeMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface SmeRepository extends JpaRepository<SmeMember, String>, JpaSpecificationExecutor<SmeMember> {

    boolean existsByMember(Member member);

    Optional<SmeMember> findByMemberId(Long memberId);

    @Query("SELECT COUNT(v.id) FROM SmeMember v")
    long countAll();
}