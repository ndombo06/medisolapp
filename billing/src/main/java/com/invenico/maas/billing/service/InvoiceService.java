package com.invenico.maas.billing.service;

import com.invenico.maas.billing.dto.response.InvoiceResponse;
import com.invenico.maas.billing.enums.InvoiceStatus;
import com.invenico.maas.members.enums.InvoiceType;
import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.members.enums.BillingCycle;
import com.invenico.maas.members.model.Member;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

public interface InvoiceService {
    InvoiceResponse findInvoiceById(Long invoiceId);

    Invoice findInvoice(Long invoiceId);

    Page<InvoiceResponse> findAllInvoicesByMemberId(Long memberId, InvoiceStatus status, PageRequest pageRequest);

    Page<InvoiceResponse> findAll(InvoiceStatus status, PageRequest of);

    InvoiceResponse resendInvoice(Long invoiceId, HttpServletRequest servletRequest);

    Page<InvoiceResponse> findAllMemberInvoices(PageRequest pageRequest, InvoiceStatus status);

    void processUpgradedMemberBilling(Member primaryMember, Member previousPrimaryMember);

    void save(Invoice invoice);

    @Transactional
    Invoice createMemberInvoice(Member member, InvoiceType invoiceType,
                                String billingPeriodKey);

    void createSmeInvoice(Member member, BillingCycle billingCycle);

    void createCashFuneralInvoice(Member member, BillingCycle billingCycle);
}
