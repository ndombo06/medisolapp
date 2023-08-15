package com.invenico.maas.billing.jobs.individual;

import com.invenico.maas.billing.enums.InvoiceStatus;
import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.model.InvoiceItem;
import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.members.model.Individual;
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
public class IndividualMembersBillingProcessor implements ItemProcessor<Individual, Invoice> {

    private final MemberService memberService;

    private final InvoiceService invoiceService;

    public IndividualMembersBillingProcessor(MemberService memberService, InvoiceService invoiceService) {
        this.memberService = memberService;
        this.invoiceService = invoiceService;
    }

    @Override
    public Invoice process(Individual individual) {

        log.info("---> Process invoice for individual id [{}]", individual.getId());
        List<InvoiceItem> items = new ArrayList<>();
        val member = memberService.findByIndividualId(individual.getId());

        invoiceService.extractInvoiceItems(items, member);

        BigDecimal subtotal = items.stream().map(InvoiceItem::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        val invoice = new Invoice();
        invoice.setIndividual(individual);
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
