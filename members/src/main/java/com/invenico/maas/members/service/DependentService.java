package com.invenico.maas.members.service;

import com.invenico.maas.commons.service.ReadBaseService;
import com.invenico.maas.members.dto.request.CreateDependentRequest;
import com.invenico.maas.members.dto.response.MemberWaitingPeriodResponse;
import com.invenico.maas.members.model.Dependent;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

public interface DependentService extends ReadBaseService<Dependent> {
    Dependent createDependent(CreateDependentRequest request);

    Dependent updateDependent(CreateDependentRequest request);

    Page<Dependent> findAllDependentsByMemberId(PageRequest pageRequest, long memberId, String searchQuery);

    Dependent findDependentByMemberNumber(String memberNumber);

    void save(Dependent dependent);

    List<Dependent> findAllDependentsByMemberId(Long memberId);

    void saveAll(List<Dependent> dependentList);

    List<Dependent> findAllDependentsByPlanId(Long planId);

    List<MemberWaitingPeriodResponse> findBenefitsWaitingPeriods(Long dependentId);
}
