package com.invenico.maas.members.schedulers;

import static java.util.Objects.nonNull;

import com.invenico.maas.members.service.DependentService;
import com.invenico.maas.members.service.MemberService;
import com.invenico.maas.members.service.PlanHistoryService;
import lombok.val;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PlanChangeScheduler {

  private final PlanHistoryService planHistoryService;

  private final DependentService dependentService;

  private final MemberService memberService;

  public PlanChangeScheduler(PlanHistoryService planHistoryService,
      DependentService dependentService, MemberService memberService) {
    this.planHistoryService = planHistoryService;
    this.dependentService = dependentService;
    this.memberService = memberService;
  }

  @Scheduled(cron = "0 1 1 * * ?")
  public void cron() {
    val planHistories = planHistoryService.findAllPlanHistoryStartToday();

    planHistories.forEach(planHistory -> {
      if (nonNull(planHistory.getDependent())) {
        val dependent = planHistory.getDependent();
        dependent.setPlan(planHistory.getNewPlan());
        dependentService.save(dependent);
      }

      if (nonNull(planHistory.getMember())) {
        val member = planHistory.getMember();
        member.setPlan(planHistory.getNewPlan());
        memberService.save(member);
      }
    });
  }
}
