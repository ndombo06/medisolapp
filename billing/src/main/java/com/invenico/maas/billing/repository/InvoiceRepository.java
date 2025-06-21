package com.invenico.maas.billing.repository;

import com.invenico.maas.billing.enums.InvoiceStatus;
import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.commons.jpa.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface InvoiceRepository extends BaseRepository<Invoice> {

    Page<Invoice> findAllByMemberIdAndStatus(Long individualId, InvoiceStatus status, Pageable pageRequest);

    Page<Invoice> findAllByMemberId(Long individualId, Pageable pageRequest);

    Page<Invoice> findAllByStatus(InvoiceStatus status, Pageable pageRequest);
}
