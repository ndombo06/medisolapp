package com.invenico.maas.members.service;

import com.invenico.maas.commons.service.ReadBaseService;
import com.invenico.maas.members.dto.request.ChangePrincipalMemberPlanRequest;
import com.invenico.maas.members.model.PlanHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public interface PlanHistoryService extends ReadBaseService<PlanHistory> {

    Page<PlanHistory> findAllByMemberId(Long memberId, PageRequest pageRequest, String searchQuery);

    PlanHistory changeMemberPlan(ChangePrincipalMemberPlanRequest request);

    List<PlanHistory> findAllPlanHistoryStartToday();
}
