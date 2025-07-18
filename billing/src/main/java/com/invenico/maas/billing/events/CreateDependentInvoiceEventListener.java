package com.invenico.maas.billing.events;

import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.members.events.CreateDependentInvoiceEvent;
import com.invenico.maas.members.model.Member;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CreateDependentInvoiceEventListener implements ApplicationListener<CreateDependentInvoiceEvent> {

    private final InvoiceService invoiceService;

    @Override
    public void onApplicationEvent(CreateDependentInvoiceEvent event) {

        final Member dependent = event.getDependent();
        final Member primaryMember = dependent.getHouseholdHead();

        final Invoice invoice = invoiceService.processDependentBilling(dependent, primaryMember);

        log.info("---> Invoice [{}] processed", invoice);
        invoiceService.saveInvoice(invoice);
    }
}
