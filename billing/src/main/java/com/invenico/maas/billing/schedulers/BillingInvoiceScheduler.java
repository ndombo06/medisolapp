package com.invenico.maas.billing.schedulers;

import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.repository.InvoiceRepository;
import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.members.enums.BillingCycle;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.service.MemberService;
import com.invenico.maas.members.utils.BillingCycleUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class BillingInvoiceScheduler {

    private final MemberService memberService;
    private final InvoiceService invoiceService;
    private final InvoiceRepository invoiceRepository;

    private static final int MAX_SIZE = 100;

    @Scheduled(cron = "0 30 0 * * *") // Daily at 12:30 AM
    public void generateInvoicesByBillingCycle() {
        log.info("🔁 Starting billing cycle-aware invoice generation...");

        int page = 0;
        Page<Member> memberPage;

        final LocalDate today = LocalDate.now();

        do {
            memberPage = memberService.findAllPrimaryMembers(PageRequest.of(page, MAX_SIZE));

            for (final Member member : memberPage.getContent()) {
                final BillingCycle cycle = member.getPlan().getBillingCycle();
                final LocalDate cycleStart = BillingCycleUtil.cycleStart(today, cycle);

                // Only bill if today is the start of the member's billing cycle
                if (!today.equals(cycleStart)) continue;

                final String billingPeriodKey = BillingCycleUtil.getBillingPeriodKey(cycle, today);
                boolean alreadyInvoiced = invoiceRepository.existsByMemberIdAndPeriodBilled(member.getId(), billingPeriodKey);

                if (!alreadyInvoiced) {
                    try {
                        final Invoice invoice = invoiceService.createMemberInvoice(member);
                        invoice.setPeriodBilled(billingPeriodKey);
                        final Invoice persistedInvoice = invoiceService.save(invoice);
                        val invoiceItems = invoice.getItems()
                                .stream()
                                .peek(invoiceItem -> invoiceItem.setInvoice(persistedInvoice))
                                .toList();
                        persistedInvoice.setInvoiceNumber(String.format("%07d", persistedInvoice.getId()));
                        invoiceService.save(persistedInvoice);
                        invoiceService.saveAll(invoiceItems);

                        log.info("✅ Invoice created for member [{}] for [{}]", member.getId(), billingPeriodKey);
                    } catch (Exception e) {
                        log.error("❌ Failed to create invoice for member [{}]: {}", member.getId(), e.getMessage(), e);
                    }
                } else {
                    log.info("⏭️ Invoice already exists for member [{}] for [{}]", member.getId(), billingPeriodKey);
                }
            }

            page++;
        } while (!memberPage.isLast());

        log.info("✅ Billing cycle invoice generation completed.");
    }
}
