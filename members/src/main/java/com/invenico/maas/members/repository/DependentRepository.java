package com.invenico.maas.members.repository;

import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.members.model.Dependent;
import java.util.List;
import java.util.Optional;

public interface DependentRepository extends BaseRepository<Dependent> {

  Optional<Dependent> findByMemberNumber(String memberNumber);

  List<Dependent> findAllByMemberId(Long memberId);

  List<Dependent> findAllByPlanId(Long planId);
}
