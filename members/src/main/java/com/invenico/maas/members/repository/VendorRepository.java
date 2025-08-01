package com.invenico.maas.members.repository;

import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.Vendor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface VendorRepository extends JpaRepository<Vendor, String>, JpaSpecificationExecutor<Vendor> {

    boolean existsByMember(Member member);

    Optional<Vendor> findByMemberId(Long memberId);
}