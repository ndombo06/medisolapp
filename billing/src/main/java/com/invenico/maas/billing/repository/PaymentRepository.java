package com.invenico.maas.billing.repository;

import com.invenico.maas.billing.dto.response.PaymentResponse;
import com.invenico.maas.billing.enums.PaymentStatus;
import com.invenico.maas.billing.model.Payment;
import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.members.enums.Currency;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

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

    @Query(value = "select * from payment p where p.agent_id = (select a.id from agent a inner join user u on a.user_id = u.id where u.username =:username" +
            ")", nativeQuery = true)
    Page<Payment> findAllByAgentUsername(@Param("username") String username, Pageable pageRequest);

    @Transactional
    @Modifying
    @Query(value = "update payment set settlement_status = 'COMPLETED' where payout_id = :payoutId", nativeQuery = true)
    void updatePaidPaymentStatus(@Param("payoutId") Long payoutId);

    @Query(value = "select * from payment where settlement_status is null and agent_id is not null and payment_status ='SUCCESS'", nativeQuery = true)
    List<Payment> findAgentDuePayments();

    @Query(value = "select * from payment where settlement_status is null and agent_id=:agentId and currency =:currencyCode and payment_status ='PAID'", nativeQuery = true)
    List<Payment> findDuePaymentsByAgentIdAndCurrency(@Param("agentId") String agentId, @Param("currencyCode") Currency currencyCode);

    Page<PaymentResponse> findByPayoutId(Long payoutId, Pageable pageable);
}
