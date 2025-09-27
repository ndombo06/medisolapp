package com.invenico.maas.billing.impl;

import com.invenico.maas.billing.clients.PaymentGatewayRequest;
import com.invenico.maas.billing.clients.PaymentGatewayResponse;
import com.invenico.maas.billing.dto.request.*;
import com.invenico.maas.billing.dto.response.*;
import com.invenico.maas.billing.enums.*;
import com.invenico.maas.billing.mappers.PaymentGatewayRequestMapper;
import com.invenico.maas.billing.mappers.PaymentMapper;
import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.model.Payment;
import com.invenico.maas.billing.properties.PaymentProperties;
import com.invenico.maas.billing.repository.PaymentRepository;
import com.invenico.maas.billing.service.PaymentGatewayService;
import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.billing.service.PaymentService;
import com.invenico.maas.commons.enums.Parameters;
import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.commons.jpa.SystemConfigsRepository;
import com.invenico.maas.members.enums.*;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.service.MemberService;
import com.invenico.maas.members.service.SmeService;
import com.invenico.maas.usermanager.model.User;
import com.invenico.maas.usermanager.service.UserService;
import com.invenico.maas.usermanager.utils.AuthenticatedUserUtil;
import jakarta.persistence.OptimisticLockException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.hibernate.StaleStateException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static com.invenico.maas.billing.enums.InvoiceStatus.CANCELLED;
import static com.invenico.maas.billing.enums.InvoiceStatus.PAID;
import static com.invenico.maas.billing.enums.PaymentStatus.*;
import static com.invenico.maas.members.enums.PaymentType.*;
import static com.invenico.maas.commons.BeanValidator.validate;
import static com.invenico.maas.members.enums.MemberStatus.PAYMENT_PENDING;
import static java.util.Objects.nonNull;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;

    private final InvoiceService invoiceService;

    private final MemberService memberService;

    private final AuthenticatedUserUtil authenticatedUserUtil;

    private final PaymentProperties paymentProperties;

    private final PaymentMapper paymentMapper;

    private final SmeService smeService;

    private final UserService userService;

    private final SystemConfigsRepository systemConfigsRepository;

    private final PaymentGatewayService paymentGatewayService;

    private final PaymentGatewayRequestMapper paymentGatewayRequestMapper;

    private List<PaymentResponse> findAllPaymentsByInvoiceId(Long invoiceId) {
        return paymentRepository.findAllByInvoiceId(invoiceId)
                .stream()
                .map(paymentMapper::map)
                .toList();
    }

    @Override
    public Page<PaymentResponse> findAllPaymentsByInvoiceId(Long invoiceId, PageRequest pageRequest) {
        return paymentRepository.findAllByInvoiceId(invoiceId, pageRequest)
                .map(paymentMapper::map);
    }

    @Override
    public Page<PaymentResponse> findAllPaymentByMemberId(Long memberId, PageRequest pageRequest) {
        return paymentRepository.findAllByMemberId(memberId, pageRequest)
                .map(paymentMapper::map);
    }

    @Override
    public Page<PaymentResponse> findAllPayments(PageRequest pageRequest) {
        return paymentRepository.findAll(pageRequest)
                .map(paymentMapper::map);
    }

    @Override
    public PaymentResponse findById(long paymentId) {
        final Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RecordNotFoundException("Payment record not found"));
        return paymentMapper.map(payment);
    }

    @Override
    public PaymentProcessingResponse makeInvoicePayment(PayInvoicePaymentRequest request) {
        validate(request);

        final Invoice invoice = invoiceService.findInvoice(request.getInvoiceId());
        validateInvoice(invoice);

        return makeInvoicePayment(invoice);
    }

    @Override
    public Page<PaymentResponse> findAllMemberPayments(final PageRequest pageRequest) {
        final String memberNumber = authenticatedUserUtil.getUsername();
        return paymentRepository.findAllByMemberMemberNumber(memberNumber, pageRequest)
                .map(paymentMapper::map);
    }

    @Override
    public Page<PaymentResponse> findAgentPayments(final PageRequest pageRequest) {
        final String username = authenticatedUserUtil.getUsername();

        return paymentRepository.findAllByAgentUsername(username, pageRequest)
                .map(paymentMapper::map);
    }

    @Override
    @Transactional
    public void completedStatusUpdate(Long completedPayoutTransactionId) {
        paymentRepository.updatePaidPaymentStatus(completedPayoutTransactionId);
    }

    @Override
    public void addPayoutTransactionIdToPayment(Long payoutTransactionId, Collection<Payment> payments) {
        payments.forEach(
                payment -> {
                    payment.setPayoutId(payoutTransactionId);
                    payment.setSettlementStatus(SettlementStatus.IN_PROGRESS);
                }
        );

        paymentRepository.saveAll(payments);

        log.debug("### Added payout transaction to commission");

    }

    @Override
    public List<Payment> findDuePaymentsByAgentIdAndCurrency(String agentId, Currency currencyCode) {
        return paymentRepository.findDuePaymentsByAgentIdAndCurrency(agentId, currencyCode);
    }

    @Override
    public List<Payment> findAgentDuePayments() {
        return paymentRepository.findAgentDuePayments();
    }

    @Override
    public Page<PaymentResponse> findPaymentsByPayoutId(final Long payoutId, final PageRequest pageRequest) {
        return paymentRepository.findByPayoutId(payoutId, pageRequest);
    }

    @Override
    public List<RegistrationFeeResponse> findRegistrationFee() {
        final String username = authenticatedUserUtil.getUsername();
        final List<RegistrationFeeResponse> responses = new ArrayList<>();

        final MemberStatus memberStatus = memberService.findMemberStatus(username);
        if (memberStatus != null) {
            responses.add(buildFeeResponse(
                    PaymentType.MEMBER_REGISTRATION,
                    Parameters.MEMBER_REGISTRATION_FEE,
                    Parameters.MEMBER_REGISTRATION_CURRENCY,
                    memberStatus != PAYMENT_PENDING
            ));
        }

        final SmeStatus smeStatus = smeService.findSmeStatus(username);
        if (smeStatus != null) {
            responses.add(buildFeeResponse(
                    SME_REGISTRATION,
                    Parameters.SME_REGISTRATION_FEE,
                    Parameters.SME_REGISTRATION_CURRENCY,
                    smeStatus != SmeStatus.PAYMENT_PENDING
            ));
        }

        return responses;
    }

    private RegistrationFeeResponse buildFeeResponse(final PaymentType type, final Parameters feeParam,
                                                     final Parameters currencyParam, final boolean alreadyPaid) {

        final String feeStr = systemConfigsRepository.findValueByParameter(feeParam)
                .orElse(type == SME_REGISTRATION ? "10" : "1");
        final String currencyStr = systemConfigsRepository.findValueByParameter(currencyParam).orElse("USD");

        final RegistrationFeeResponse response = new RegistrationFeeResponse();
        response.setAmount(new BigDecimal(feeStr));
        response.setCurrency(Currency.valueOf(currencyStr));
        response.setPaymentType(type);
        response.setPaid(alreadyPaid);

        return response;
    }

    @Override
    public Page<PaymentResponse> findServiceProviderPayments(PageRequest pageRequest, String memberNumber) {
        final String username = authenticatedUserUtil.getUsername();
        final User user = userService.findByUsername(username);

        if (nonNull(memberNumber)) {
            return paymentRepository.findAllByServiceProviderIdAndMemberMemberNumber(user.getServiceProviderId(),
                    memberNumber, pageRequest).map(paymentMapper::map);
        }

        return paymentRepository.findAllByServiceProviderId(user.getServiceProviderId(), pageRequest)
                .map(paymentMapper::map);
    }

    @Override
    @Transactional
    public void processPaymentResponse(PaymentStatusResponse response, String transactionReference) {
        log.info("→ Processing payment response: {}", response);

        int retries = 3;
        while (retries > 0) {
            try {
                final Payment payment = paymentRepository.findByTransactionReference(transactionReference)
                        .orElseThrow(() -> new RecordNotFoundException(
                                "Payment not found for reference: " + response.getOrderReference()));

                updatePayment(payment, response);
                updateInvoiceAndSubscription(payment);
                updateRegistration(payment);

                return;

            } catch (ObjectOptimisticLockingFailureException | OptimisticLockException | StaleStateException ex) {
                retries--;
                if (retries == 0) {
                    log.error("Failed to process payment after retries due to concurrent modification: {}", transactionReference, ex);
                    throw ex;
                }
                log.warn("Optimistic lock failure while processing payment [{}], retrying... ({} left)", transactionReference, retries);

                try {
                    Thread.sleep(100L);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    private void updatePayment(final Payment payment, final PaymentStatusResponse response) {
        final PaymentStatus newStatus = getPaymentStatus(response.getStatus(), payment);

        payment.setGatewayTransactionStatus(response.getStatus());
        payment.setGatewayTransactionReference(response.getReference());
        payment.setPaymentStatus(newStatus);
        payment.setPaymentMethod(nonNull(payment.getPaymentMethod()) ? payment.getPaymentMethod() : response.getPaymentOption());

        paymentRepository.saveAndFlush(payment);
    }

    private void updateInvoiceAndSubscription(final Payment payment) {
        final Invoice invoice = payment.getInvoice();
        if (invoice == null) return;

        final InvoiceStatus invoiceStatus = InvoiceStatus.getInvoiceStatus(payment.getPaymentStatus());

        if (invoiceStatus == InvoiceStatus.PAID) {
            invoice.setStatus(PAID);
            updateSubscriptionRenewal(payment, invoice);
        } else if (invoice.getStatus() == InvoiceStatus.PAID) {
            invoice.setStatus(PAID);
        } else {
            invoice.setStatus(invoiceStatus);
        }

        invoiceService.save(invoice);
    }

    private void updateSubscriptionRenewal(final Payment payment, final Invoice invoice) {
        if (MEMBER_SUBSCRIPTION.equals(payment.getPaymentType())) {
            final Member member = payment.getMember();
            final int limit = member.getPlan().getVisitLimit();
            member.setRemainingVisits(limit);
            memberService.save(member);

        } else if (SME_SUBSCRIPTION.equals(payment.getPaymentType())) {
            Optional.ofNullable(payment.getVendorId())
                    .map(smeService::getSmeById)
                    .ifPresent(sme -> smeService.updateSubscription(sme.getId(), invoice.getPeriodBilled()));
        }
    }

    private void updateRegistration(final Payment payment) {
        if (PaymentType.MEMBER_REGISTRATION.equals(payment.getPaymentType())
                && payment.getPaymentStatus() == SUCCESS) {
            final Member member = payment.getMember();
            member.setStatus(MemberStatus.ACTIVE);
            memberService.save(member);
        }

        if (SME_REGISTRATION.equals(payment.getPaymentType()) && payment.getPaymentStatus() == SUCCESS) {
            Optional.ofNullable(payment.getVendorId())
                    .map(smeService::getSmeById)
                    .ifPresent(sme -> smeService.updateSmeStatus(sme.getId(), SmeStatus.PENDING_APPROVAL));
        }
    }


    static boolean isOlderThan30Minutes(Date createDate) {
        long thirtyMinutesInMillis = 30 * 60 * 1000;
        return System.currentTimeMillis() - createDate.getTime() > thirtyMinutesInMillis;
    }

    private static PaymentStatus getPaymentStatus(final String status, final Payment payment) {

        if ("PAID".equalsIgnoreCase(status)) {
            return SUCCESS;
        }
        if ("EXPIRED".equalsIgnoreCase(status)) {
            return FAILED;
        }

        try {
            final PaymentStatus paymentStatus = PaymentStatus.valueOf(status);
            if (PENDING == paymentStatus && isOlderThan30Minutes(payment.getCreatedDate())) {
                return FAILED;
            }
            return paymentStatus;
        } catch (Exception e) {
            log.error("Payment status error: {}", e.getMessage());
            return PaymentStatus.FAILED;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<String> findAllPendingPayments(PageRequest pageRequest) {
        return paymentRepository.findAllByPaymentStatusIsIn(List.of(PROCESSING, PENDING), pageRequest);
    }

    @Override
    public PaymentResponse findByTransactionReference(final String transactionReference) {
        return paymentRepository.findByTransactionReference(transactionReference)
                .map(paymentMapper::map)
                .orElseThrow(() -> new RecordNotFoundException("Payment not found"));
    }

    @Override
    public PaymentProcessingResponse makeInvoicePayment(final Invoice invoice) {

        val member = invoice.getMember();

        Payment payment = new Payment();
        payment.setPaymentDate(LocalDate.now());
        payment.setAmount(invoice.getTotal());
        payment.setMember(member);
        payment.setCurrency(invoice.getCurrency());
        payment.setInvoice(invoice);
        payment.setPaymentStatus(PaymentStatus.PROCESSING);
        payment.setPaymentType(InvoiceType.resolvePaymentType(invoice.getInvoiceType()));
        payment.setTransactionReference(UUID.randomUUID().toString());
        payment.setAgent(member.getAgent() != null ? member.getAgent() : null);

        final Long serviceProviderId = member.getServiceProvider().getId();

        payment.setServiceProviderId(serviceProviderId);

        payment = paymentRepository.save(payment);

        final PaymentGatewayRequest paymentGatewayRequest = paymentGatewayRequestMapper.toRequest(
                payment, invoice, member, paymentProperties);

        try {
            final PaymentGatewayResponse response = paymentGatewayService.initiatePaymentGateway(
                    paymentGatewayRequest, serviceProviderId, payment.getPaymentType());

            payment.setGatewayResponseMessage(response.getResponseMessage());
            payment.setGatewayResponseCode(response.getResponseCode());
            payment.setPaymentUrl(response.getPaymentUrl());
            payment.setGatewayTransactionReference(response.getTransactionReference());
            paymentRepository.save(payment);

            return PaymentProcessingResponse.builder()
                    .transactionReference(paymentGatewayRequest.getOrderReference())
                    .paymentStatus(PaymentStatus.PROCESSING)
                    .gatewayTransactionReference(response.getTransactionReference())
                    .paymentUrl(response.getPaymentUrl())
                    .build();

        } catch (Exception e) {
            log.error("---> Error initiating payment gateway {}", e.getMessage());
            payment.setPaymentStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);
            return PaymentProcessingResponse.builder()
                    .transactionReference(paymentGatewayRequest.getOrderReference())
                    .paymentStatus(PaymentStatus.FAILED)
                    .message(e.getMessage())
                    .build();
        }
    }

    @Override
    public PaymentProcessingResponse makeInvoiceExpressPayment(final PayInvoiceExpressPaymentRequest request) {
        validate(request);

        final Invoice invoice = invoiceService.findInvoice(request.getInvoiceId());

        validateInvoice(invoice);

        val member = invoice.getMember();

        Payment payment = new Payment();
        payment.setPaymentDate(LocalDate.now());
        payment.setAmount(invoice.getTotal());
        payment.setPaymentMethod(request.getPaymentMethod().name());
        payment.setMember(member);
        payment.setCurrency(invoice.getCurrency());
        payment.setInvoice(invoice);
        payment.setPaymentStatus(PaymentStatus.PROCESSING);
        payment.setPaymentType(InvoiceType.resolvePaymentType(invoice.getInvoiceType()));
        payment.setTransactionReference(UUID.randomUUID().toString());
        payment.setAgent(member.getAgent() != null ? member.getAgent() : null);

        final Long serviceProviderId = member.getServiceProvider().getId();
        payment.setServiceProviderId(serviceProviderId);

        payment = paymentRepository.save(payment);

        final PaymentGatewayRequest paymentGatewayRequest = paymentGatewayRequestMapper.toRequest(
                payment, invoice, member, paymentProperties);
        paymentGatewayRequest.setPaymentMobileNumber(request.getPaymentMobileNumber());

        try {
            final PaymentGatewayResponse response = paymentGatewayService.initiateExpressPayment(request.getPaymentMethod(),
                    paymentGatewayRequest, serviceProviderId, payment.getPaymentType());

            payment.setGatewayResponseMessage(response.getResponseMessage());
            payment.setGatewayResponseCode(response.getResponseCode());
            payment.setPaymentUrl(response.getPaymentUrl());
            payment.setGatewayTransactionReference(response.getTransactionReference());
            paymentRepository.save(payment);

            return PaymentProcessingResponse.builder()
                    .transactionReference(paymentGatewayRequest.getOrderReference())
                    .paymentStatus(PaymentStatus.valueOf(response.getStatus()))
                    .gatewayTransactionReference(response.getTransactionReference())
                    .paymentUrl(response.getPaymentUrl())
                    .message(response.getResponseMessage())
                    .build();

        } catch (Exception e) {
            log.error("---> Error initiating payment gateway {}", e.getMessage(), e);
            payment.setPaymentStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);
            return PaymentProcessingResponse.builder()
                    .transactionReference(paymentGatewayRequest.getOrderReference())
                    .paymentStatus(PaymentStatus.FAILED)
                    .message(e.getMessage())
                    .build();
        }
    }

    @Override
    public PaymentProcessingResponse confirmPayment(ConfirmExpressPaymentRequest request) {
        validate(request);

        final Payment payment = paymentRepository.findByTransactionReference(request.getTransactionReference())
                .orElseThrow(() -> new RecordNotFoundException("Payment not found for transaction reference " + request.getTransactionReference()));

        final PaymentGatewayResponse response = paymentGatewayService.confirmPayment(payment, request);

        int retries = 3;
        while (retries > 0) {
            try {
                updatePayment(response, payment);
                updateInvoiceAndSubscription(payment);
                updateRegistration(payment);

            } catch (ObjectOptimisticLockingFailureException | OptimisticLockException | StaleStateException ex) {
                retries--;
                if (retries == 0) {
                    log.error("Failed to process payment after retries due to concurrent modification: {}",
                            payment.getTransactionReference(), ex);
                    throw ex;
                }
                log.warn("Optimistic lock failure while confirming payment [{}], retrying... ({} left)",
                        payment.getTransactionReference(), retries);
                try {
                    Thread.sleep(100L);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        return PaymentProcessingResponse.builder()
                .transactionReference(payment.getTransactionReference())
                .paymentStatus(PaymentStatus.valueOf(response.getStatus()))
                .gatewayTransactionReference(response.getTransactionReference())
                .paymentUrl(response.getPaymentUrl())
                .message(response.getResponseMessage())
                .build();
    }

    private void updatePayment(final PaymentGatewayResponse response, final Payment payment) {
        final PaymentStatus newStatus = getPaymentStatus(response.getStatus(), payment);
        payment.setPaymentStatus(newStatus);
        payment.setGatewayResponseMessage(response.getResponseMessage());
        payment.setGatewayResponseCode(response.getResponseCode());
        payment.setGatewayTransactionReference(response.getTransactionReference());

        paymentRepository.save(payment);
    }

    private void validateInvoice(final Invoice invoice) {
        if (CANCELLED == invoice.getStatus()) {
            throw new InvalidRequestException("The invoice has been cancelled");
        }

        if (PAID == invoice.getStatus()) {
            throw new InvalidRequestException("The invoice has been paid");
        }

        val payments = findAllPaymentsByInvoiceId(invoice.getId());

        final boolean anyProcessingPayment = payments.stream()
                .anyMatch(paymentResponse -> paymentResponse.getPaymentStatus() == PROCESSING);

        if (anyProcessingPayment) {
            throw new InvalidRequestException("Another payment transaction is still in progress");
        }

    }
}
