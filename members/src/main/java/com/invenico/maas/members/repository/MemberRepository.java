package com.invenico.maas.members.repository;

import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.members.model.Member;

import java.util.List;

public interface MemberRepository extends BaseRepository<Member> {

    Member findAllByMemberNumber(String memberNumber);

    List<Member> findAllByPlanId(Long planId);
}
