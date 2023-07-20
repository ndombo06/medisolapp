package com.invenico.maas.members.service;

import com.invenico.maas.commons.service.ReadBaseService;
import com.invenico.maas.members.dto.request.ChangeCorporateGroupPlanRequest;
import com.invenico.maas.members.dto.request.ChangeDependentPlanRequest;
import com.invenico.maas.members.dto.request.ChangePrincipalMemberPlanRequest;
import com.invenico.maas.members.model.PlanHistory;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

public interface PlanHistoryService extends ReadBaseService<PlanHistory> {

  Page<PlanHistory> findAllByMemberId(Long memberId, PageRequest pageRequest, String searchQuery);

  Page<PlanHistory> findAllByDependentId(Long dependentId, PageRequest pageRequest, String searchQuery);

  PlanHistory changeMemberPlan(ChangePrincipalMemberPlanRequest request);

  PlanHistory changeDependentPlan(ChangeDependentPlanRequest request);

  void changeCorporateGroupPlan(ChangeCorporateGroupPlanRequest request);

  List<PlanHistory> findAllPlanHistoryStartToday();
}
