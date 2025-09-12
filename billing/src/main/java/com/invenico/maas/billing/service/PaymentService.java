package com.invenico.maas.billing.service;

import com.invenico.maas.billing.dto.request.PayInvoicePaymentRequest;
import com.invenico.maas.billing.dto.request.MakeRegistrationPaymentRequest;
import com.invenico.maas.billing.dto.request.PayRegistrationPaymentRequest;
import com.invenico.maas.billing.dto.response.PaymentProcessingResponse;
import com.invenico.maas.billing.dto.response.PaymentResponse;
import com.invenico.maas.billing.dto.response.PaymentStatusResponse;
import com.invenico.maas.billing.dto.response.RegistrationFeeResponse;
import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.model.Payment;
import com.invenico.maas.members.enums.Currency;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.Collection;
import java.util.List;

public interface PaymentService {

    Page<PaymentResponse> findAllPaymentsByInvoiceId(Long invoiceId, PageRequest pageRequest);

    Page<PaymentResponse> findAllPaymentByMemberId(Long memberId, PageRequest pageRequest);

    Page<PaymentResponse> findAllPayments(PageRequest pageRequest);

    PaymentResponse findById(long paymentId);

    PaymentProcessingResponse makeInvoicePayment(PayInvoicePaymentRequest request);

    Page<PaymentResponse> findAllMemberPayments(PageRequest pageRequest);

    PaymentProcessingResponse makeSmeRegistrationPayment(MakeRegistrationPaymentRequest request);

    Page<PaymentResponse> findServiceProviderPayments(PageRequest pageRequest, String memberNumber);

    void processPaymentResponse(PaymentStatusResponse response, String transactionReference);

    Page<String> findAllPendingPayments(PageRequest pageRequest);

    PaymentProcessingResponse makeInvoicePayment(Invoice invoice);

    PaymentResponse findByTransactionReference(String transactionReference);

    PaymentProcessingResponse makeMemberRegistrationPayment(MakeRegistrationPaymentRequest request);

    List<RegistrationFeeResponse> findRegistrationFee();

    PaymentProcessingResponse makeRegistrationPayment(PayRegistrationPaymentRequest request);

    Page<PaymentResponse> findAgentPayments(PageRequest pageRequest);

    void completedStatusUpdate(Long completedPayoutTransactionId);

    void addPayoutTransactionIdToPayment(Long payoutTransactionId, Collection<Payment> payments);

    List<Payment> findDuePaymentsByAgentIdAndCurrency(String agentId, Currency currencyCode);

    List<Payment> findAgentDuePayments();

    Page<PaymentResponse> findPaymentsByPayoutId(Long payoutId, PageRequest pageRequest);
}
