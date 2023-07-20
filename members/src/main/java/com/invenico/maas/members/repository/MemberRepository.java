package com.invenico.maas.members.repository;

import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.members.model.Member;
import java.util.List;

public interface MemberRepository extends BaseRepository<Member> {

  List<Member> findAllByEmployerId(Long id);

  Member findAllByMemberNumber(String memberNumber);

  List<Member> findAllByPlanId(Long planId);
}
