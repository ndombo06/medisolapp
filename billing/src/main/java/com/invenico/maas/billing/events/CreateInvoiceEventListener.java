package com.invenico.maas.billing.events;

import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.members.events.CreateInvoiceEvent;
import com.invenico.maas.members.model.Member;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CreateInvoiceEventListener implements ApplicationListener<CreateInvoiceEvent> {

    private final InvoiceService invoiceService;

    @Override
    public void onApplicationEvent(CreateInvoiceEvent event) {

        final Member member = event.getMember();

        final Invoice invoice = invoiceService.createMemberInvoice(member);

        final Invoice persistedInvoice = invoiceService.save(invoice);
        log.info("---> Persisted Invoice id [{}]", persistedInvoice.getId());
        val invoiceItems = invoice.getItems()
                .stream()
                .peek(invoiceItem -> invoiceItem.setInvoice(persistedInvoice))
                .toList();
        persistedInvoice.setInvoiceNumber(String.format("%07d", persistedInvoice.getId()));
        invoiceService.save(persistedInvoice);
        invoiceService.saveAll(invoiceItems);
    }
}
