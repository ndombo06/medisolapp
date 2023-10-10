package com.invenico.maas.billing.impl;

import static com.invenico.maas.billing.enums.InvoiceStatus.CANCELLED;
import static com.invenico.maas.billing.enums.InvoiceStatus.PAID;
import static com.invenico.maas.billing.enums.InvoiceStatus.PARTIALLY_PAID;
import static com.invenico.maas.commons.BeanValidator.validate;
import static org.apache.commons.collections.CollectionUtils.isEmpty;

import com.invenico.maas.billing.dto.request.MakeIndividualPaymentRequest;
import com.invenico.maas.billing.dto.request.MakePaymentRequest;
import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.model.Payment;
import com.invenico.maas.billing.repository.PaymentRepository;
import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.billing.service.PaymentService;
import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.members.enums.ContributionStatus;
import com.invenico.maas.members.model.Allocation;
import com.invenico.maas.members.repository.IndividualRepository;
import com.invenico.maas.members.service.EmployerService;
import com.invenico.maas.members.service.MemberService;
import java.math.BigDecimal;
import java.util.List;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;

    private final InvoiceService invoiceService;

    private final MemberService memberService;

    private final EmployerService employerService;

    private final IndividualRepository individualRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository,
                              InvoiceService invoiceService, MemberService memberService,
                              EmployerService employerService, IndividualRepository individualRepository) {
        this.paymentRepository = paymentRepository;
        this.invoiceService = invoiceService;
        this.memberService = memberService;
        this.employerService = employerService;
        this.individualRepository = individualRepository;
    }

    @Override
    public Payment makePayment(MakePaymentRequest makePaymentRequest) {
        validate(makePaymentRequest);

        Invoice invoice = invoiceService.findInvoice(makePaymentRequest.getInvoiceId());

        validateInvoice(invoice, makePaymentRequest.getAmount());

        val employer = employerService.findById(makePaymentRequest.getEmployerId());
        invoice = invoiceService.save(invoice);
        Payment payment = new Payment();
        payment.setPaymentDate(makePaymentRequest.getPaymentDate());
        payment.setPaymentMethod(makePaymentRequest.getPaymentMethod());
        payment.setAmount(makePaymentRequest.getAmount());
        payment.setEmployer(employer);
        payment.setInvoice(invoice);
        payment.setCurrency(makePaymentRequest.getCurrency());

        payment = paymentRepository.save(payment);

        Allocation allocation = new Allocation();
        allocation.setContributionStatus(PAID == invoice.getStatus() ? ContributionStatus.FULLY_PAID :
                ContributionStatus.PARTIALLY_PAID);
        allocation.setContributionId(invoice.getMonthBilled());

        employer.setAllocation(allocation);

        employerService.save(employer);

        return payment;
    }

    @Override
    public Payment makePayment(MakeIndividualPaymentRequest makePaymentRequest) {
        validate(makePaymentRequest);

        Invoice invoice = invoiceService.findInvoice(makePaymentRequest.getInvoiceId());

        validateInvoice(invoice, makePaymentRequest.getAmount());

        val member = memberService.findByIndividualId(makePaymentRequest.getIndividualId());
        invoice = invoiceService.save(invoice);
        Payment payment = new Payment();
        payment.setPaymentDate(makePaymentRequest.getPaymentDate());
        payment.setPaymentMethod(makePaymentRequest.getPaymentMethod());
        payment.setAmount(makePaymentRequest.getAmount());
        payment.setIndividual(member.getIndividual());
        payment.setCurrency(makePaymentRequest.getCurrency());
        payment.setInvoice(invoice);

        payment = paymentRepository.save(payment);

        Allocation allocation = new Allocation();
        allocation.setContributionStatus(PAID == invoice.getStatus() ? ContributionStatus.FULLY_PAID :
                ContributionStatus.PARTIALLY_PAID);
        allocation.setContributionId(invoice.getMonthBilled());

        val individual = member.getIndividual();
        individual.setAllocation(allocation);

        individualRepository.save(individual);

        return payment;
    }

    private void validateInvoice(Invoice invoice, BigDecimal amount) {
        if (CANCELLED == invoice.getStatus()) {
            throw new InvalidRequestException("The invoice has been cancelled");
        }

        if (PAID == invoice.getStatus()) {
            throw new InvalidRequestException("The invoice has been payment");
        }

        //TODO handle differences in currencies
        BigDecimal totalPaidAmount = BigDecimal.ZERO;
        val payments = findAllPaymentsByInvoiceId(invoice.getId());
        if (!isEmpty(payments)) {
            totalPaidAmount = payments.stream()
                    .map(Payment::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        val newTotalAmount = totalPaidAmount.add(amount);
        if (newTotalAmount.compareTo(invoice.getTotal()) > 0) {
            throw new InvalidRequestException("Total paid amount exceed expected amount of : " + invoice.getTotal());
        }

        if (newTotalAmount.compareTo(invoice.getTotal()) == 0) {
            invoice.setStatus(PAID);
        }

        if (newTotalAmount.compareTo(invoice.getTotal()) < 0) {
            invoice.setStatus(PARTIALLY_PAID);
        }
    }

    private List<Payment> findAllPaymentsByInvoiceId(Long invoiceId) {
        return paymentRepository.findAllByInvoiceId(invoiceId);
    }

    @Override
    public Page<Payment> findAllPaymentsByInvoiceId(Long invoiceId, PageRequest pageRequest) {
        return paymentRepository.findAllByInvoiceId(invoiceId, pageRequest);
    }

    @Override
    public Page<Payment> findAllPaymentsByEmployerId(Long employerId, PageRequest pageRequest) {
        return paymentRepository.findAllPaymentsByEmployerId(employerId, pageRequest);
    }

    @Override
    public Page<Payment> findAllPaymentsByIndividualId(Long individualId, PageRequest pageRequest) {
        return paymentRepository.findAllByIndividualId(individualId, pageRequest);
    }

    @Override
    public Page<Payment> findAllPayments(PageRequest pageRequest) {
        return paymentRepository.findAll(pageRequest);
    }

    @Override
    public Payment findById(long paymentId) {
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RecordNotFoundException("Payment record not found"));
    }
}
