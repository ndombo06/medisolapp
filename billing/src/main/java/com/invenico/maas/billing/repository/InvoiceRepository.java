package com.invenico.maas.billing.repository;

import com.invenico.maas.billing.enums.InvoiceStatus;
import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.commons.jpa.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface InvoiceRepository extends BaseRepository<Invoice> {

    Page<Invoice> findAllByMemberIdAndStatus(Long memberId, InvoiceStatus status, Pageable pageRequest);

    Page<Invoice> findAllByMemberId(Long memberId, Pageable pageRequest);

    Page<Invoice> findAllByStatus(InvoiceStatus status, Pageable pageRequest);

    Page<Invoice> findAllByMemberMemberNumber(String memberNumber, Pageable pageRequest);

    Page<Invoice> findAllByMemberMemberNumberAndStatus(String memberNumber, InvoiceStatus status,
                                                           Pageable pageRequest);

    boolean existsByMemberIdAndPeriodBilled(Long memberId, String billingPeriodKey);

    List<Invoice> findByMemberIdAndPeriodBilled(Long memberId, String billingPeriodKey);
}
