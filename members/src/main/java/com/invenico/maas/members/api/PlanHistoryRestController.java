package com.invenico.maas.members.api;

import com.invenico.maas.auditlibrary.annotations.Audit;
import com.invenico.maas.auditlibrary.audit.ActionType;
import com.invenico.maas.members.dto.request.ChangePrincipalMemberPlanRequest;
import com.invenico.maas.members.model.PlanHistory;
import com.invenico.maas.members.service.PlanHistoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/plan-histories")
public class PlanHistoryRestController {

    private final PlanHistoryService planHistoryService;

    public PlanHistoryRestController(PlanHistoryService planHistoryService) {
        this.planHistoryService = planHistoryService;
    }

    @PutMapping("/change-principal-member-plan")
    @Audit(resource = "Member Plans", action = "Change Member Plan", actionType = ActionType.UPDATE)
    public PlanHistory changeMemberPlan(@RequestBody ChangePrincipalMemberPlanRequest request) {
        return planHistoryService.changeMemberPlan(request);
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

}

