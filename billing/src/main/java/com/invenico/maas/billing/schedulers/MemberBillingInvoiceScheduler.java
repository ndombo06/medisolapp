package com.invenico.maas.billing.schedulers;

import com.invenico.maas.members.enums.InvoiceType;
import com.invenico.maas.billing.repository.InvoiceRepository;
import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.members.enums.BillingCycle;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.service.MemberService;
import com.invenico.maas.members.utils.BillingCycleUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

import static com.invenico.maas.members.enums.Relationship.SELF;
/*
@Slf4j
@Component
@RequiredArgsConstructor
public class MemberBillingInvoiceScheduler {

    private final MemberService memberService;
    private final InvoiceService invoiceService;
    private final InvoiceRepository invoiceRepository;

    private static final int MAX_SIZE = 100;

    @Scheduled(cron = "${cron.member-billing-job:0 30 0 * * *}") // Daily at 12:30 AM
    public void generateInvoicesByBillingCycle() {
        log.info("Starting member billing cycle invoice generation...");

        int page = 0;
        Page<Member> memberPage;

        final LocalDate today = LocalDate.now();

        do {
            memberPage = memberService.findAllActiveMembers(PageRequest.of(page, MAX_SIZE));

            for (final Member member : memberPage.getContent()) {
                final BillingCycle cycle = member.getPlan().getBillingCycle();
                final LocalDate cycleStart = BillingCycleUtil.cycleStart(today, cycle);

                // Only bill if today is the start of the member's billing cycle
                if (!today.equals(cycleStart)) continue;

                final InvoiceType invoiceType = SELF == member.getRelationship() ?
                        InvoiceType.MEMBER_PRIMARY : InvoiceType.MEMBER_DEPENDENT;

                final String billingPeriodKey = BillingCycleUtil.getBillingPeriodKey(cycle, today);
                boolean alreadyInvoiced = invoiceRepository.existsByMemberIdAndPeriodBilledAndInvoiceType(member.getId(),
                        billingPeriodKey, invoiceType);

                if (!alreadyInvoiced) {
                    try {
                        invoiceService.createMemberInvoice(member, invoiceType);
                        member.setRemainingVisits(0);
                        member.setLastResetDate(cycleStart);
                        final LocalDate next = BillingCycleUtil.nextCycleStart(cycleStart, cycle);
                        member.setNextBillingDate(next);
                        memberService.save(member);

                        log.info("Invoice created for member [{}] for [{}]", member.getId(), billingPeriodKey);
                    } catch (Exception e) {
                        log.error("Failed to create invoice for member [{}]: {}", member.getId(), e.getMessage(), e);
                    }
                } else {
                    log.info("Invoice already exists for member [{}] for [{}]", member.getId(), billingPeriodKey);
                }
            }

            page++;
        } while (!memberPage.isLast());

        log.info("Billing cycle invoice generation completed.");
    }
}*/
