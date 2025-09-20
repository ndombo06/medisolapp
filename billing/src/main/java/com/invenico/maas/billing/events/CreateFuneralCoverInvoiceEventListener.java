package com.invenico.maas.billing.events;

import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.members.enums.BillingCycle;
import com.invenico.maas.members.events.CreateFuneralCoverInvoiceEvent;
import com.invenico.maas.members.model.Member;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CreateFuneralCoverInvoiceEventListener implements ApplicationListener<CreateFuneralCoverInvoiceEvent> {

    private final InvoiceService invoiceService;
    private final BillingCycle billingCycle = BillingCycle.MONTHLY;

    @Override
    public void onApplicationEvent(CreateFuneralCoverInvoiceEvent event) {

        final Member member = event.getMember();

        invoiceService.createCashFuneralInvoice(member, billingCycle);

    }
}
