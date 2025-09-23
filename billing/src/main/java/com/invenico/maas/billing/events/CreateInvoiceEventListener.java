package com.invenico.maas.billing.events;

import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.members.enums.BillingCycle;
import com.invenico.maas.members.enums.InvoiceType;
import com.invenico.maas.members.enums.Relationship;
import com.invenico.maas.members.events.CreateInvoiceEvent;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.utils.BillingCycleUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class CreateInvoiceEventListener implements ApplicationListener<CreateInvoiceEvent> {

    private final InvoiceService invoiceService;

    @Override
    public void onApplicationEvent(CreateInvoiceEvent event) {

        final Member member = event.getMember();

        final LocalDate today = LocalDate.now();
        final BillingCycle cycle = member.getPlan().getBillingCycle();
        final String billingPeriodKey = BillingCycleUtil.getBillingPeriodKey(cycle, today);

        final Invoice invoice = invoiceService.createMemberInvoice(member, event.getInvoiceType(), billingPeriodKey);

        log.info("---> Created invoice [{}] for member id [{}]", invoice.getId(), member.getId());
    }
}
