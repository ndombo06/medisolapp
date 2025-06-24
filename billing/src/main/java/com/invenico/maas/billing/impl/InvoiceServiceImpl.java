package com.invenico.maas.billing.impl;

import static com.invenico.maas.commons.ObjectMap.mapToEntity;
import static java.util.Objects.nonNull;

import com.invenico.maas.billing.dto.response.InvoiceItemResponse;
import com.invenico.maas.billing.dto.response.InvoiceResponse;
import com.invenico.maas.billing.enums.InvoiceStatus;
import com.invenico.maas.billing.events.SendInvoiceEvent;
import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.model.InvoiceItem;
import com.invenico.maas.billing.repository.InvoiceItemRepository;
import com.invenico.maas.billing.repository.InvoiceRepository;
import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.Plan;
import com.invenico.maas.members.utils.AuthenticatedUserUtil;
import jakarta.servlet.http.HttpServletRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;

    private final InvoiceItemRepository invoiceItemRepository;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final AuthenticatedUserUtil authenticatedUserUtil;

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
        val invoiceResponse = mapToEntity(invoice, InvoiceResponse.class);

        val invoiceItems = invoiceItemRepository.findAllByInvoice(invoice)
                .stream()
                .map(invoiceItem -> {
                    val invoiceItemResponse = mapToEntity(invoiceItem, InvoiceItemResponse.class);
                    invoiceItemResponse.setPlanName(invoiceItem.getPlan().getName());
                    return invoiceItemResponse;
                }).toList();
        invoiceResponse.setInvoiceItems(invoiceItems);
        return invoiceResponse;
    }

    @Override
    public void extractInvoiceItems(List<InvoiceItem> items, Member member) {

        try {
            val amount = getAmount(member.getPlan(), member.getDob());

            val invoiceItem = InvoiceItem.with(member.getMemberNumber(), member.getName(), member.getPlan(), amount);
            items.add(invoiceItem);

        } catch (InvalidRequestException e) {
            log.info("---> Failed to generate invoice item for member number : [{}] due to : [{}] ",
                    member.getMemberNumber(), e.getMessage());
        }
    }

    @Override
    public BigDecimal getAmount(Plan plan, LocalDate dob) {
        int age = Period.between(dob, LocalDate.now()).getYears();
        return plan.getRates()
                .stream()
                .filter(rate -> age >= rate.getMinAge() && age <= rate.getMaxAge())
                .findFirst()
                .orElseThrow(() -> new InvalidRequestException("No age band available for age : " + age))
                .getPrice();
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
    public Page<InvoiceResponse> findAllMemberInvoices(final PageRequest pageRequest) {
        final String memberNumber = authenticatedUserUtil.getUsername();
        return invoiceRepository.findAllByMemberMemberNumber(memberNumber, pageRequest)
                .map(this::getInvoiceResponse);
    }
}
