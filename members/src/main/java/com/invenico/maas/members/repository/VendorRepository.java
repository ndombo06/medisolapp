package com.invenico.maas.members.repository;

import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface VendorRepository extends JpaRepository<Vendor, String>, JpaSpecificationExecutor<Vendor> {

    boolean existsByMember(Member member);

    Vendor findByMemberId(Long memberId);
}