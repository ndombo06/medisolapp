package com.invenico.maas.billing.jobs;

import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.members.model.Member;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;

@Slf4j
public class MembersBillingProcessor implements ItemProcessor<Member, Invoice> {

    private final InvoiceService invoiceService;

    public MembersBillingProcessor(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @Override
    public Invoice process(final Member member) {
        return invoiceService.createMemberInvoice(member);
    }
}
