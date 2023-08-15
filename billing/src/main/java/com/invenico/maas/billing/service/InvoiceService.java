package com.invenico.maas.billing.service;

import com.invenico.maas.billing.dto.response.InvoiceResponse;
import com.invenico.maas.billing.enums.InvoiceStatus;
import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.model.InvoiceItem;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.Plan;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface InvoiceService {
    InvoiceResponse findInvoiceById(Long invoiceId);

    Invoice findInvoice(Long invoiceId);

    Page<InvoiceResponse> findAllInvoicesByEmployerId(Long employerId, InvoiceStatus status, PageRequest of);

    Page<InvoiceResponse> findAllInvoicesByIndividualId(Long individualId, InvoiceStatus status, PageRequest pageRequest);

    Page<InvoiceResponse> findAll(InvoiceStatus status, PageRequest of);

    void extractInvoiceItems(List<InvoiceItem> items, Member member);

    BigDecimal getAmount(Plan plan, LocalDate dob);

    InvoiceResponse resendInvoice(Long invoiceId, HttpServletRequest servletRequest);

    Invoice save(Invoice invoice);
}
