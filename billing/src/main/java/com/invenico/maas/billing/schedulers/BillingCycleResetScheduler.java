// 1. SCHEDULER: reset all members’ credits to zero at each billing‐cycle boundary  
// -------------------------------------------------------------------------------

package com.invenico.maas.billing.schedulers;

import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.repository.MemberRepository;
import com.invenico.maas.members.utils.BillingCycleUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BillingCycleResetScheduler {

    private final MemberRepository memberRepository;

    /**
     * Runs every day at midnight.
     * If today is the start of a member’s billing cycle, zero out their currentCredits.
     */
    @Scheduled(cron = "${cron.billing-cycle-reset-job:0 0 0 * * *}")
    @Transactional
    public void resetVisitBalances() {

        log.info("Reset VISIT BALANCES");
        final LocalDate today = LocalDate.now();
        int page = 0;
        int size = 500;

        Page<Member> members;
        do {
            members = memberRepository.findAll(PageRequest.of(page, size));

            List<Member> toUpdate = new ArrayList<>();
            for (Member m : members) {
                if (today.equals(BillingCycleUtil.cycleStart(today, m.getPlan().getBillingCycle()))) {
                    m.setRemainingVisits(0);
                    m.setLastResetDate(today);
                    final LocalDate start = BillingCycleUtil.cycleStart(today, m.getPlan().getBillingCycle());
                    final LocalDate next = BillingCycleUtil.nextCycleStart(start, m.getPlan().getBillingCycle());
                    m.setNextBillingDate(next);
                    toUpdate.add(m);
                }
            }

            if (!toUpdate.isEmpty()) {
                memberRepository.saveAll(toUpdate);
            }

            page++;

        } while (members.hasNext());
        log.info("Reset VISIT BALANCES COMPLETED");
    }

}

