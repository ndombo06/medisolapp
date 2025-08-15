package com.invenico.maas.billing.repository;

import com.invenico.maas.billing.dto.response.ValidateMembershipResponse;
import com.invenico.maas.billing.enums.InvoiceStatus;
import com.invenico.maas.billing.enums.InvoiceType;
import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.commons.jpa.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface InvoiceRepository extends BaseRepository<Invoice> {

    Page<Invoice> findAllByMemberIdAndStatus(Long memberId, InvoiceStatus status, Pageable pageRequest);

    Page<Invoice> findAllByMemberId(Long memberId, Pageable pageRequest);

    Page<Invoice> findAllByStatus(InvoiceStatus status, Pageable pageRequest);

    Page<Invoice> findAllByMemberMemberNumber(String memberNumber, Pageable pageRequest);

    Page<Invoice> findAllByMemberMemberNumberAndStatus(String memberNumber, InvoiceStatus status,
                                                       Pageable pageRequest);

    boolean existsByMemberIdAndPeriodBilledAndInvoiceType(Long memberId, String billingPeriodKey,
                                                          InvoiceType invoiceType);

    boolean existsByMemberIdAndPeriodBilledAndStatusAndInvoiceType(Long memberId, String periodBilled,
                                                                   InvoiceStatus status, InvoiceType invoiceType);

    @Query(value = """
                select new com.invenico.maas.billing.dto.response.ValidateMembershipResponse(
                    i.member_number,
                    i.member_name,
                    i.invoice_number,
                    i.currency,
                    i.amount
                )
                from invoice i
                where i.status in ('UNPAID', 'PAYMENT_FAILED')
                  and i.member_number = :memberNumber
                order by i.createdDate desc limit 1
            """, nativeQuery = true)
    ValidateMembershipResponse findUnpaidInvoice(@Param("memberNumber") String memberNumber);

    Optional<Invoice> findByMemberNumberAndInvoiceNumber(String invoiceNumber, String memberNumber);
}
