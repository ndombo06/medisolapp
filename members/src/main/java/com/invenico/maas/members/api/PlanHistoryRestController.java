package com.invenico.maas.members.api;

import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.members.dto.request.ChangeCorporateGroupPlanRequest;
import com.invenico.maas.members.dto.request.ChangeDependentPlanRequest;
import com.invenico.maas.members.dto.request.ChangePrincipalMemberPlanRequest;
import com.invenico.maas.members.model.Employer;
import com.invenico.maas.members.model.PlanHistory;
import com.invenico.maas.members.service.PlanHistoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/plan-histories")
public class PlanHistoryRestController {

  private final PlanHistoryService planHistoryService;

  public PlanHistoryRestController(PlanHistoryService planHistoryService) {
    this.planHistoryService = planHistoryService;
  }

  @PutMapping("/change-dependent-plan")
  public PlanHistory changeDependentPlan(@RequestBody ChangeDependentPlanRequest request) {
    return planHistoryService.changeDependentPlan(request);
  }

  @PutMapping("/change-principal-member-plan")
  public PlanHistory changeMemberPlan(@RequestBody ChangePrincipalMemberPlanRequest request) {
    return planHistoryService.changeMemberPlan(request);
  }

  @PutMapping("/change-corporate-group-plan")
  public GenericResponse changeCorporateGroupPlan(@RequestBody ChangeCorporateGroupPlanRequest request){
    planHistoryService.changeCorporateGroupPlan(request);
    return new GenericResponse("Plan successfully changed");
  }

  @GetMapping("/{planHistoryId}")
  public PlanHistory getPlanHistoryById(@PathVariable Long planHistoryId) {
    return planHistoryService.findById(planHistoryId);
  }

  @GetMapping("/{page}/{size}")
  public Page<PlanHistory> getPaginatedPlanHistories(@PathVariable int page, @PathVariable int size,
      @RequestParam(required = false) String searchQuery) {
    return planHistoryService.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC,
        "createdDate")), searchQuery);
  }

  @GetMapping("/member/{memberId}/{page}/{size}")
  public Page<PlanHistory> getPaginatedPlanHistoriesByMember(@PathVariable Long memberId,
      @PathVariable int page, @PathVariable int size,
      @RequestParam(required = false) String searchQuery) {
    return planHistoryService.findAllByMemberId(memberId,
        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdDate")), searchQuery);
  }

  @GetMapping("/dependent/{dependentId}/{page}/{size}")
  public Page<PlanHistory> getPaginatedPlanHistoriesByDependent(@PathVariable Long dependentId,
      @PathVariable int page, @PathVariable int size,
      @RequestParam(required = false) String searchQuery) {
    return planHistoryService.findAllByDependentId(dependentId,
        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdDate")), searchQuery);
  }


}

