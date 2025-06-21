package com.invenico.maas.members.schedulers;

import static java.util.Objects.nonNull;

import com.invenico.maas.members.service.MemberService;
import com.invenico.maas.members.service.PlanHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PlanChangeScheduler {

    private final PlanHistoryService planHistoryService;

    private final MemberService memberService;

    @Scheduled(cron = "0 1 1 * * ?")
    public void cron() {
        val planHistories = planHistoryService.findAllPlanHistoryStartToday();

        planHistories.forEach(planHistory -> {

            if (nonNull(planHistory.getMember())) {
                val member = planHistory.getMember();
                member.setPlan(planHistory.getNewPlan());
                memberService.save(member);
            }
        });
    }
}
