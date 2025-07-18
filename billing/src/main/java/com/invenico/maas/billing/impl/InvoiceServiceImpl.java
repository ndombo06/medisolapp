package com.invenico.maas.billing.impl;

import com.invenico.maas.billing.dto.response.InvoiceResponse;
import com.invenico.maas.billing.enums.InvoiceStatus;
import com.invenico.maas.billing.events.SendInvoiceEvent;
import com.invenico.maas.billing.mappers.InvoiceMapper;
import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.model.InvoiceItem;
import com.invenico.maas.billing.repository.InvoiceItemRepository;
import com.invenico.maas.billing.repository.InvoiceRepository;
import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.members.enums.BillingCycle;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.service.MemberService;
import com.invenico.maas.members.utils.BillingCycleUtil;
import com.invenico.maas.usermanager.utils.AuthenticatedUserUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static java.util.Objects.nonNull;

@Slf4j
@Service
@RequiredArgsConstructor
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;

    private final InvoiceItemRepository invoiceItemRepository;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final AuthenticatedUserUtil authenticatedUserUtil;

    private final MemberService memberService;

    private final InvoiceMapper invoiceMapper;

    @Override
    public InvoiceResponse findInvoiceById(Long invoiceId) {

        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RecordNotFoundException("Invoice record not found"));
        return getInvoiceResponse(invoice);
    }

    @Override
    public Invoice findInvoice(Long invoiceId) {
        return invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RecordNotFoundException("Invoice record not found"));
    }

    @Override
    public Page<InvoiceResponse> findAllInvoicesByMemberId(Long memberId, InvoiceStatus status,
                                                           PageRequest pageRequest) {
        if (nonNull(status)) {
            return invoiceRepository.findAllByMemberIdAndStatus(memberId, status, pageRequest)
                    .map(this::getInvoiceResponse);
        }
        return invoiceRepository.findAllByMemberId(memberId, pageRequest)
                .map(this::getInvoiceResponse);
    }

    @Override
    public Page<InvoiceResponse> findAll(InvoiceStatus status, PageRequest pageRequest) {
        if (nonNull(status)) {
            return invoiceRepository.findAllByStatus(status, pageRequest)
                    .map(this::getInvoiceResponse);
        }
        return invoiceRepository.findAll(pageRequest)
                .map(this::getInvoiceResponse);
    }

    private InvoiceResponse getInvoiceResponse(Invoice invoice) {
        val invoiceResponse = invoiceMapper.map(invoice);

        val invoiceItems = invoiceItemRepository.findAllByInvoice(invoice)
                .stream()
                .map(invoiceMapper::map).toList();
        invoiceResponse.setInvoiceItems(invoiceItems);
        return invoiceResponse;
    }

    @Override
    public InvoiceResponse resendInvoice(Long invoiceId, HttpServletRequest servletRequest) {
        val invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RecordNotFoundException("Invoice not found"));

        applicationEventPublisher.publishEvent(new SendInvoiceEvent(this, invoice, servletRequest));

        return getInvoiceResponse(invoice);
    }

    @Override
    public Invoice save(Invoice invoice) {
        return invoiceRepository.save(invoice);
    }

    @Override
    public Page<InvoiceResponse> findAllMemberInvoices(final PageRequest pageRequest, InvoiceStatus status) {
        final String memberNumber = authenticatedUserUtil.getUsername();
        if (status != null) {
            return invoiceRepository.findAllByMemberMemberNumberAndStatus(memberNumber, status, pageRequest)
                    .map(this::getInvoiceResponse);
        }
        return invoiceRepository.findAllByMemberMemberNumber(memberNumber, pageRequest)
                .map(this::getInvoiceResponse);
    }

    @Override
    public Invoice createMemberInvoice(final Member member) {

        log.info("---> Process invoice for member id [{}]", member.getId());
        final List<InvoiceItem> invoiceItems = extractInvoiceItems(member);

        final BigDecimal subtotal = invoiceItems.stream().map(InvoiceItem::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        final Invoice invoice = new Invoice();
        invoice.setMember(member);
        invoice.setStatus(InvoiceStatus.UNPAID);
        invoice.setSubTotal(subtotal);
        invoice.setEmail(member.getEmail());
        invoice.setTotal(subtotal);
        invoice.setItems(invoiceItems);
        invoice.setBilledTo(member.getName());
        invoice.setDueDate(LocalDate.now().plusMonths(1).minusDays(5));
        invoice.setInvoicingDate(LocalDate.now());
        invoice.setCurrency(member.getPlan().getCurrency());

        final LocalDate today = LocalDate.now();
        final BillingCycle cycle = member.getPlan().getBillingCycle();
        final String billingPeriodKey = BillingCycleUtil.getBillingPeriodKey(cycle, today);
        invoice.setPeriodBilled(billingPeriodKey);

        return invoice;
    }

    private List<InvoiceItem> extractInvoiceItems(final Member member) {
        final List<InvoiceItem> items = new ArrayList<>();

        final List<Member> dependents = memberService.findAllDependentsByMemberId(member.getId());
        if (!CollectionUtils.isEmpty(dependents)) {
            dependents.stream()
                    .map(this::createInvoiceItem)
                    .forEach(items::add);
        }

        items.add(createInvoiceItem(member));

        return items;
    }

    private InvoiceItem createInvoiceItem(final Member member) {
        final BigDecimal amount = member.getPlan().getPrice();
        return InvoiceItem.with(
                member.getMemberNumber(),
                member.getName(),
                member.getPlan(),
                amount);
    }

    @Override
    public Invoice processDependentBilling(final Member dependent, final Member primaryMember) {
        log.info("---> Processing billing for new dependent [{}] under primary member [{}]",
                dependent.getId(), primaryMember.getId());

        final LocalDate today = LocalDate.now();
        final BillingCycle cycle = primaryMember.getPlan().getBillingCycle();
        final String billingPeriodKey = BillingCycleUtil.getBillingPeriodKey(cycle, today);

        final List<Invoice> invoices = invoiceRepository.findByMemberIdAndPeriodBilled(
                primaryMember.getId(), billingPeriodKey);

        final Optional<Invoice> unpaidInvoiceOpt = invoices.stream()
                .filter(inv -> InvoiceStatus.UNPAID.equals(inv.getStatus()) ||
                        InvoiceStatus.PAYMENT_FAILED.equals(inv.getStatus()))
                .findFirst();

        final InvoiceItem dependentItem = createInvoiceItem(dependent);

        if (unpaidInvoiceOpt.isPresent()) {
            final Invoice unpaidInvoice = unpaidInvoiceOpt.get();
            unpaidInvoice.getItems().add(dependentItem);

            final BigDecimal updatedTotal = unpaidInvoice.getItems().stream()
                    .map(InvoiceItem::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            unpaidInvoice.setSubTotal(updatedTotal);
            unpaidInvoice.setTotal(updatedTotal);

            return invoiceRepository.save(unpaidInvoice);

        } else {
            final Invoice newInvoice = new Invoice();
            newInvoice.setMember(primaryMember);
            newInvoice.setStatus(InvoiceStatus.UNPAID);
            newInvoice.setItems(List.of(dependentItem));
            newInvoice.setSubTotal(dependentItem.getAmount());
            newInvoice.setTotal(dependentItem.getAmount());
            newInvoice.setEmail(primaryMember.getEmail());
            newInvoice.setBilledTo(primaryMember.getName());
            newInvoice.setDueDate(LocalDate.now().plusMonths(1).minusDays(5));
            newInvoice.setInvoicingDate(today);
            newInvoice.setCurrency(primaryMember.getPlan().getCurrency());
            newInvoice.setPeriodBilled(billingPeriodKey);

            return invoiceRepository.save(newInvoice);
        }
    }

    @Override
    public void saveInvoice(final Invoice invoice) {
        final Invoice persistedInvoice = invoiceRepository.save(invoice);
        val invoiceItems = invoice.getItems()
                .stream()
                .peek(invoiceItem -> invoiceItem.setInvoice(persistedInvoice))
                .toList();
        persistedInvoice.setInvoiceNumber(String.format("%07d", persistedInvoice.getId()));
        invoiceRepository.save(persistedInvoice);
        invoiceItemRepository.saveAll(invoiceItems);
    }

    @Override
    public Invoice processUpgradedMemberBilling(final Member primaryMember, final Member previousPrimaryMember) {
        log.info("---> Processing billing for upgraded member [{}]", primaryMember.getId());

        final LocalDate today = LocalDate.now();
        final BillingCycle cycle = primaryMember.getPlan().getBillingCycle();
        final String billingPeriodKey = BillingCycleUtil.getBillingPeriodKey(cycle, today);

        final List<Invoice> invoices = invoiceRepository.findByMemberIdAndPeriodBilled(
                previousPrimaryMember.getId(), billingPeriodKey);

        final boolean anyPaid = invoices.stream().anyMatch(invoice -> InvoiceStatus.PAID.equals(invoice.getStatus()));

        if (anyPaid) {
            return null;
        }

        return createMemberInvoice(primaryMember);
    }
}
