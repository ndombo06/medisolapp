package com.invenico.maas.billing.jobs.corporate;

import com.invenico.maas.billing.enums.InvoiceStatus;
import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.model.InvoiceItem;
import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.members.model.Employer;
import com.invenico.maas.members.service.MemberService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.batch.item.ItemProcessor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class CorporateMembersBillingProcessor implements ItemProcessor<Employer, Invoice> {

    private final MemberService memberService;

    private final InvoiceService invoiceService;

    public CorporateMembersBillingProcessor(MemberService memberService, InvoiceService invoiceService) {
        this.memberService = memberService;
        this.invoiceService = invoiceService;
    }

    @Override
    public Invoice process(Employer employer) {

        log.info("---> Process invoice for employer id [{}]", employer.getId());
        List<InvoiceItem> items = new ArrayList<>();
        val members = memberService.findAllMembersByEmployerId(employer.getId());

        members.forEach(member -> {
            invoiceService.extractInvoiceItems(items, member);
        });

        BigDecimal subtotal = items.stream().map(InvoiceItem::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        val invoice = new Invoice();
        invoice.setEmployer(employer);
        invoice.setEmail(employer.getEmail());
        invoice.setMonthBilled(YearMonth.now());
        invoice.setStatus(InvoiceStatus.UNPAID);
        invoice.setSubTotal(subtotal);
        invoice.setItems(items);
        invoice.setDueDate(LocalDate.now().plusMonths(1).minusDays(5));
        invoice.setInvoicingDate(LocalDate.now());
        invoice.setBilledTo(employer.getName());

        return invoice;

    }
}
