package com.invenico.maas.billing.events;

import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.members.events.CreateInvoiceEvent;
import com.invenico.maas.members.model.Member;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

        log.info("---> Created invoice [{}] for member id [{}]", invoice.getId(), member.getId());
    }
}
