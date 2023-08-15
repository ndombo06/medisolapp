package com.invenico.maas.billing.service;

import com.invenico.maas.billing.dto.request.MakeIndividualPaymentRequest;
import com.invenico.maas.billing.dto.request.MakePaymentRequest;
import com.invenico.maas.billing.model.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

public interface PaymentService {
    Payment makePayment(MakePaymentRequest makePaymentRequest);

    Payment makePayment(MakeIndividualPaymentRequest request);

    Page<Payment> findAllPaymentsByInvoiceId(Long invoiceId, PageRequest pageRequest);

    Page<Payment> findAllPaymentsByEmployerId(Long employerId, PageRequest pageRequest);

    Page<Payment> findAllPaymentsByIndividualId(Long individualId, PageRequest pageRequest);

    Page<Payment> findAllPayments(PageRequest pageRequest);

    Payment findById(long paymentId);
}
