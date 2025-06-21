package com.invenico.maas.billing.jobs;

import com.invenico.maas.billing.enums.InvoiceStatus;
import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.model.InvoiceItem;
import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.members.model.Member;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.batch.item.ItemProcessor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class MembersBillingProcessor implements ItemProcessor<Member, Invoice> {

    private final InvoiceService invoiceService;

    public MembersBillingProcessor(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @Override
    public Invoice process(Member member) {

        log.info("---> Process invoice for individual id [{}]", member.getId());
        List<InvoiceItem> items = new ArrayList<>();

        invoiceService.extractInvoiceItems(items, member);

        BigDecimal subtotal = items.stream().map(InvoiceItem::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        val invoice = new Invoice();
        invoice.setMember(member);
        invoice.setMonthBilled(YearMonth.now());
        invoice.setStatus(InvoiceStatus.UNPAID);
        invoice.setSubTotal(subtotal);
        invoice.setEmail(member.getEmail());
        invoice.setItems(items);
        invoice.setBilledTo(member.getName());
        invoice.setDueDate(LocalDate.now().plusMonths(1).minusDays(5));
        invoice.setInvoicingDate(LocalDate.now());

        return invoice;

    }
}
