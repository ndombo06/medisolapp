package com.invenico.maas.billing.repository;

import com.invenico.maas.billing.model.Payment;
import com.invenico.maas.commons.jpa.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PaymentRepository extends BaseRepository<Payment> {
    Page<Payment> findAllByIndividualId(Long individualId, Pageable pageRequest);

    Page<Payment> findAllPaymentsByEmployerId(Long employerId, Pageable pageRequest);

    Page<Payment> findAllByInvoiceId(Long invoiceId, Pageable pageRequest);

    List<Payment> findAllByInvoiceId(Long invoiceId);
}
