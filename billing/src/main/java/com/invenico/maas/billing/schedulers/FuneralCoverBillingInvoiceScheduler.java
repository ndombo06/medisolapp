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

@Slf4j
@Component
@RequiredArgsConstructor
public class FuneralCoverBillingInvoiceScheduler {

    private final MemberService memberService;
    private final InvoiceService invoiceService;
    private final InvoiceRepository invoiceRepository;

    private static final int MAX_SIZE = 100;
    private final BillingCycle billingCycle = BillingCycle.MONTHLY;

    //@Scheduled(cron = "${cron.funeral-cover-billing-job:0 30 2 * * *}") // Daily at 01:30 AM
    public void generateInvoicesByBillingCycle() {
        log.info("Starting funeral cover billing cycle invoice generation...");

        int page = 0;
        Page<Member> memberPage;

        final LocalDate today = LocalDate.now();

        do {
            memberPage = memberService.findEnrolledFuneralCoverMembers(PageRequest.of(page, MAX_SIZE));

            for (final Member member : memberPage.getContent()) {

                final LocalDate cycleStart = BillingCycleUtil.cycleStart(today, billingCycle);

                if (!today.equals(cycleStart)) continue;

                final String billingPeriodKey = BillingCycleUtil.getBillingPeriodKey(billingCycle, today);

                boolean alreadyInvoiced = invoiceRepository.existsByMemberIdAndPeriodBilledAndInvoiceType(
                        member.getId(), billingPeriodKey, InvoiceType.CASH_FUNERAL_COVER);

                if (!alreadyInvoiced) {
                    try {
                        invoiceService.createCashFuneralInvoice(member, billingCycle);

                        log.info("Invoice created for funeral cover [{}] for [{}]", member.getId(), billingPeriodKey);
                    } catch (Exception e) {
                        log.error("Failed to create invoice for funeral cover [{}]: {}", member.getId(), e.getMessage(), e);
                    }
                } else {
                    log.info("Invoice already exists for funeral cover [{}] for [{}]", member.getId(), billingPeriodKey);
                }
            }

            page++;
        } while (!memberPage.isLast());

        log.info("Billing cycle invoice generation completed.");
    }
}
