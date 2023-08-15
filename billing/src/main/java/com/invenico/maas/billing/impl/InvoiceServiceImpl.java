package com.invenico.maas.billing.impl;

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
import com.invenico.maas.members.service.DependentService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

import static com.invenico.maas.commons.ObjectMap.mapToEntity;
import static java.util.Objects.nonNull;

@Slf4j
@Service
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;

    private final InvoiceItemRepository invoiceItemRepository;

    private final DependentService dependentService;

    private final ApplicationEventPublisher applicationEventPublisher;

    public InvoiceServiceImpl(InvoiceRepository invoiceRepository,
                              InvoiceItemRepository invoiceItemRepository, DependentService dependentService, ApplicationEventPublisher applicationEventPublisher) {
        this.invoiceRepository = invoiceRepository;
        this.invoiceItemRepository = invoiceItemRepository;
        this.dependentService = dependentService;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Override
    public InvoiceResponse findInvoiceById(Long invoiceId) {

        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RecordNotFoundException("Invoice record not found"));
        return getInvoiceResponse(invoice);
    }

    @Override
    public Invoice findInvoice(Long invoiceId){
        return invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RecordNotFoundException("Invoice record not found"));
    }

    @Override
    public Page<InvoiceResponse> findAllInvoicesByEmployerId(Long employerId, InvoiceStatus status,
                                                             PageRequest pageRequest) {
        if (nonNull(status)) {
            return invoiceRepository.findAllByEmployerIdAndStatus(employerId, status, pageRequest)
                    .map(this::getInvoiceResponse);
        }
        return invoiceRepository.findAllByEmployerId(employerId, pageRequest)
                .map(this::getInvoiceResponse);
    }

    @Override
    public Page<InvoiceResponse> findAllInvoicesByIndividualId(Long individualId, InvoiceStatus status,
                                                               PageRequest pageRequest) {
        if (nonNull(status)) {
            return invoiceRepository.findAllByIndividualIdAndStatus(individualId, status, pageRequest)
                    .map(this::getInvoiceResponse);
        }
        return invoiceRepository.findAllByIndividualId(individualId, pageRequest)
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

            dependentService.findAllDependentsByMemberId(member.getId())
                    .forEach(dependent -> {
                        val decimalAmount = getAmount(dependent.getPlan(), dependent.getDateOfBirth());
                        val item = InvoiceItem.with(dependent.getMemberNumber(), dependent.getName(),
                                dependent.getPlan(), decimalAmount);
                        items.add(item);
                    });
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
}
