package com.invenico.maas.billing.repository;

import com.invenico.maas.billing.enums.PaymentStatus;
import com.invenico.maas.billing.model.Payment;
import com.invenico.maas.commons.jpa.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends BaseRepository<Payment> {
    Page<Payment> findAllByMemberId(Long memberId, Pageable pageRequest);

    Page<Payment> findAllByInvoiceId(Long invoiceId, Pageable pageRequest);

    List<Payment> findAllByInvoiceId(Long invoiceId);

    Page<Payment> findAllByMemberMemberNumber(String memberNumber, Pageable pageRequest);

    Page<Payment> findAllByServiceProviderIdAndMemberMemberNumber(Long serviceProviderId, String memberNumber,
                                                                  Pageable pageable);

    Page<Payment> findAllByServiceProviderId(Long serviceProviderId, Pageable pageable);

    Optional<Payment> findByTransactionReference(String reference);

    @Query(value = "select p.transactionReference from Payment p where p.paymentStatus in (:statuses)")
    Page<String> findAllByPaymentStatusIsIn(@Param("statuses") List<PaymentStatus> statuses, Pageable pageRequest);

    @Query(value = "SELECT COALESCE(SUM(p.amount), 0) FROM payment p WHERE p.service_provider_id = :providerId AND p.payment_status = 'SUCCESS'", nativeQuery = true)
    BigDecimal sumSuccessfulByProvider(@Param("providerId") Long providerId);

    @Query(value = "select p from Payment p where p.agentId = (select a.id from Agent a inner join User u on a.user.id = u.id where u.username =:username" +
            ")")
    Page<Payment> findAllByAgentUsername(@Param("username") String username, Pageable pageRequest);
}
