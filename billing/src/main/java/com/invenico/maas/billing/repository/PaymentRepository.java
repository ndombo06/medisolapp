package com.invenico.maas.billing.repository;

import com.invenico.maas.billing.model.Payment;
import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.members.mappers.VendorMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PaymentRepository extends BaseRepository<Payment> {
    Page<Payment> findAllByMemberId(Long memberId, Pageable pageRequest);

    Page<Payment> findAllByInvoiceId(Long invoiceId, Pageable pageRequest);

    List<Payment> findAllByInvoiceId(Long invoiceId);

    Page<Payment> findAllByMemberMemberNumber(String memberNumber, Pageable pageRequest);

    Page<Payment> findAllByServiceProviderIdAndMemberMemberNumber(Long serviceProviderId, String memberNumber,
                                                                  Pageable pageable);

    Page<Payment> findAllByServiceProviderId(Long serviceProviderId, Pageable pageable);
}
