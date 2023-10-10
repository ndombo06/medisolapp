package com.invenico.maas.billing.repository;

import com.invenico.maas.billing.model.Payment;
import com.invenico.maas.commons.jpa.BaseRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PaymentRepository extends BaseRepository<Payment> {
    Page<Payment> findAllByIndividualId(Long individualId, Pageable pageRequest);

    Page<Payment> findAllPaymentsByEmployerId(Long employerId, Pageable pageRequest);

    Page<Payment> findAllByInvoiceId(Long invoiceId, Pageable pageRequest);

    List<Payment> findAllByInvoiceId(Long invoiceId);
}
