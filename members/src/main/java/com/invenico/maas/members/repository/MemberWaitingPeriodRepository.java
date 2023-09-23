package com.invenico.maas.members.repository;

import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.members.model.MemberWaitingPeriod;

import java.util.List;

public interface MemberWaitingPeriodRepository extends BaseRepository<MemberWaitingPeriod> {
    List<MemberWaitingPeriod> findAllByMemberId(Long memberId);

    List<MemberWaitingPeriod> findAllByDependentId(Long dependentId);
}
