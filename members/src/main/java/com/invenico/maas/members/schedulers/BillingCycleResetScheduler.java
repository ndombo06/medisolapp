// 1. SCHEDULER: reset all members’ credits to zero at each billing‐cycle boundary  
// -------------------------------------------------------------------------------

package com.invenico.maas.members.schedulers;

import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.repository.MemberRepository;
import com.invenico.maas.members.utils.BillingCycleUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class BillingCycleResetScheduler {

    private final MemberRepository memberRepository;

    /**
     * Runs every day at midnight.
     * If today is the start of a member’s billing cycle, zero out their currentCredits.
     */
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void resetVisitBalances() {
        final LocalDate today = LocalDate.now();
        final List<Member> all = memberRepository.findAll();

        all.stream()
                .filter(m -> today.equals(
                        BillingCycleUtil.cycleStart(today, m.getPlan().getBillingCycle())
                )).forEach(m -> {
                    m.setRemainingVisits(0);
                    m.setLastResetDate(today);
                    final LocalDate start = BillingCycleUtil.cycleStart(today, m.getPlan().getBillingCycle());
                    final LocalDate next = BillingCycleUtil.nextCycleStart(start, m.getPlan().getBillingCycle());
                    m.setNextBillingDate(next);
                });

        memberRepository.saveAll(all);
    }
}
