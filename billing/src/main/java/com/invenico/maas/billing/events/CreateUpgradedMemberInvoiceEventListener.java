package com.invenico.maas.billing.events;

import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.members.events.CreateUpgradedMemberInvoiceEvent;
import com.invenico.maas.members.model.Member;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CreateUpgradedMemberInvoiceEventListener implements ApplicationListener<CreateUpgradedMemberInvoiceEvent> {

    private final InvoiceService invoiceService;

    @Override
    public void onApplicationEvent(CreateUpgradedMemberInvoiceEvent event) {

        final Member primaryMember = event.getMember();

        final Member previousPrimaryMember = event.getPreviousMember();

        final Invoice invoice = invoiceService.processUpgradedMemberBilling(primaryMember, previousPrimaryMember);

        if (invoice != null) {
            log.info("---> Invoice [{}] processed", invoice);
            invoiceService.saveInvoice(invoice);
        }
    }
}
