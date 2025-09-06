package com.invenico.maas.billing.events;

import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.members.enums.BillingCycle;
import com.invenico.maas.members.events.CreateSmeInvoiceEvent;
import com.invenico.maas.members.model.Member;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CreateSmeInvoiceEventListener implements ApplicationListener<CreateSmeInvoiceEvent> {

    private final InvoiceService invoiceService;
    private final BillingCycle billingCycle = BillingCycle.MONTHLY;


    @Override
    public void onApplicationEvent(CreateSmeInvoiceEvent event) {

        final Member member = event.getMember();

        invoiceService.createSmeInvoice(member, billingCycle);

    }
}
