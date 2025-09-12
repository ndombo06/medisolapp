package com.invenico.maas.billing.impl;

import com.invenico.maas.billing.clients.PaymentClient;
import com.invenico.maas.billing.clients.PaymentGatewayRequest;
import com.invenico.maas.billing.clients.PaymentGatewayResponse;
import com.invenico.maas.billing.dto.request.MakeRegistrationPaymentRequest;
import com.invenico.maas.billing.dto.request.PayInvoicePaymentRequest;
import com.invenico.maas.billing.dto.request.PayRegistrationPaymentRequest;
import com.invenico.maas.billing.dto.response.*;
import com.invenico.maas.billing.enums.*;
import com.invenico.maas.billing.mappers.PaymentMapper;
import com.invenico.maas.billing.model.CouncilIntegrationDetails;
import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.model.Payment;
import com.invenico.maas.billing.properties.PaymentProperties;
import com.invenico.maas.billing.repository.IntegrationDetailsRepository;
import com.invenico.maas.billing.repository.PaymentRepository;
import com.invenico.maas.billing.service.IntegrationDetailsService;
import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.billing.service.PaymentService;
import com.invenico.maas.commons.enums.Parameters;
import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.commons.jpa.SystemConfigsRepository;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.enums.MemberStatus;
import com.invenico.maas.members.enums.SmeStatus;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.SmeMember;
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
import java.security.InvalidParameterException;
import java.time.LocalDate;
import java.util.*;

import static com.invenico.maas.billing.enums.InvoiceStatus.CANCELLED;
import static com.invenico.maas.billing.enums.InvoiceStatus.PAID;
import static com.invenico.maas.billing.enums.PaymentStatus.*;
import static com.invenico.maas.billing.enums.PaymentType.*;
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

    private final PaymentClient paymentClient;

    private final IntegrationDetailsRepository integrationDetailsRepository;

    private final PaymentProperties paymentProperties;

    private final PaymentMapper paymentMapper;

    private final SmeService smeService;

    private final UserService userService;

    private final SystemConfigsRepository systemConfigsRepository;

    private final IntegrationDetailsService integrationDetailsService;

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
    @Transactional
    public PaymentProcessingResponse makeRegistrationPayment(final PayRegistrationPaymentRequest request) {

        if (SME_REGISTRATION == request.getPaymentType()) {
            return makeSmeRegistrationPayment(request);
        }

        if (MEMBER_REGISTRATION == request.getPaymentType()) {
            return makeMemberRegistrationPayment(request);
        }

        throw new InvalidRequestException("Unsupported payment type");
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
    @Transactional
    public PaymentProcessingResponse makeSmeRegistrationPayment(final MakeRegistrationPaymentRequest request) {
        validate(request);

        final SmeMember smeMember = smeService.findByMemberId(request.getMemberId());
        if (smeMember.getVendorStatus() != SmeStatus.PAYMENT_PENDING) {
            throw new InvalidRequestException(String.format(
                    "SME %s in status %s cannot make registration payment",
                    smeMember.getId(), smeMember.getVendorStatus()));
        }

        final Member member = smeMember.getMember();

        final String fee = systemConfigsRepository.findValueByParameter(Parameters.SME_REGISTRATION_FEE)
                .orElse("10");
        final String currency = systemConfigsRepository.findValueByParameter(Parameters.SME_REGISTRATION_CURRENCY).orElse("USD");

        return processRegistrationPayment(member, fee, currency, SME_REGISTRATION, smeMember.getId());
    }

    @Override
    @Transactional
    public PaymentProcessingResponse makeMemberRegistrationPayment(MakeRegistrationPaymentRequest request) {
        validate(request);

        final Member member = memberService.findById(request.getMemberId());
        if (member.getStatus() != PAYMENT_PENDING) {
            throw new InvalidRequestException(String.format(
                    "Membership in status %s cannot make registration payment",
                    member.getStatus()));
        }

        final String fee = systemConfigsRepository.findValueByParameter(Parameters.MEMBER_REGISTRATION_FEE)
                .orElse("1");
        final String currency = systemConfigsRepository.findValueByParameter(Parameters.MEMBER_REGISTRATION_CURRENCY)
                .orElse("USD");

        return processRegistrationPayment(member, fee, currency, PaymentType.MEMBER_REGISTRATION, null);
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

    private PaymentProcessingResponse processRegistrationPayment(
            final Member member, final String fee, final String currency, final PaymentType paymentType,
            final String smeId) {

        Payment payment = new Payment();
        payment.setMember(member);
        payment.setPaymentDate(LocalDate.now());
        payment.setPaymentMethod(PaymentMethod.ONLINE_PAYMENT);
        payment.setAmount(BigDecimal.valueOf(Double.parseDouble(fee)));
        payment.setCurrency(Currency.valueOf(currency));
        payment.setPaymentType(paymentType);
        payment.setPaymentStatus(PaymentStatus.PROCESSING);
        payment.setTransactionReference(UUID.randomUUID().toString());
        payment.setServiceProviderId(member.getServiceProvider().getId());
        payment.setAgent(member.getAgent() != null ? member.getAgent() : null);

        if (smeId != null) {
            payment.setVendorId(smeId);
            payment.setVendorName(member.getName());
        }

        payment = paymentRepository.save(payment);

        final PaymentGatewayRequest gatewayRequest = getPaymentGatewayRequest(payment, member);

        try {
            final PaymentGatewayResponse response = initiatePaymentGateway(gatewayRequest,
                    member.getServiceProvider().getId(), payment.getPaymentType());

            payment.setPaymentUrl(response.getPaymentUrl());
            payment.setGatewayTransactionReference(response.getTransactionReference());
            payment.setGatewayResponseMessage(response.getResponseMessage());
            payment.setGatewayResponseCode(response.getResponseCode());
            paymentRepository.save(payment);

            return PaymentProcessingResponse.builder()
                    .transactionReference(gatewayRequest.getOrderReference())
                    .paymentStatus(PaymentStatus.PROCESSING)
                    .gatewayTransactionReference(response.getTransactionReference())
                    .paymentUrl(response.getPaymentUrl())
                    .build();

        } catch (final Exception e) {
            log.error("Payment gateway error for orderRef {}: {}", gatewayRequest.getOrderReference(), e.getMessage());
            payment.setPaymentStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);

            return PaymentProcessingResponse.builder()
                    .transactionReference(gatewayRequest.getOrderReference())
                    .paymentStatus(PaymentStatus.FAILED)
                    .build();
        }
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
        final PaymentStatus newStatus = getPaymentStatus(response, payment);

        payment.setGatewayTransactionStatus(response.getStatus());
        payment.setGatewayTransactionReference(response.getReference());
        payment.setPaymentStatus(newStatus);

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

    private static PaymentStatus getPaymentStatus(PaymentStatusResponse response, Payment payment) {

        if ("PAID".equalsIgnoreCase(response.getStatus())) {
            return SUCCESS;
        }
        if ("EXPIRED".equalsIgnoreCase(response.getStatus())) {
            return FAILED;
        }

        try {
            final PaymentStatus paymentStatus = PaymentStatus.valueOf(response.getStatus());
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
    public PaymentProcessingResponse makeInvoicePayment(final Invoice invoice) {

        val member = invoice.getMember();

        Payment payment = new Payment();
        payment.setPaymentDate(LocalDate.now());
        payment.setPaymentMethod(PaymentMethod.ONLINE_PAYMENT);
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

        final PaymentGatewayRequest paymentGatewayRequest = getPaymentGatewayRequest(payment, invoice, member);

        try {
            final PaymentGatewayResponse response = initiatePaymentGateway(paymentGatewayRequest, serviceProviderId,
                    payment.getPaymentType());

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
                    .build();
        }
    }

    @Override
    public PaymentResponse findByTransactionReference(final String transactionReference) {
        return paymentRepository.findByTransactionReference(transactionReference)
                .map(paymentMapper::map)
                .orElseThrow(() -> new RecordNotFoundException("Payment not found"));
    }

    private PaymentGatewayRequest getPaymentGatewayRequest(final Payment payment, final Invoice invoice,
                                                           final Member member) {
        log.info("---> Result url: {}", paymentProperties.getResultUrl());
        final PaymentGatewayRequest paymentGatewayRequest = new PaymentGatewayRequest();
        paymentGatewayRequest.setOrderReference(payment.getTransactionReference());
        paymentGatewayRequest.setAmount(payment.getAmount());
        paymentGatewayRequest.setReturnUrl(paymentProperties.getMemberReturnUrl());
        paymentGatewayRequest.setResultUrl(paymentProperties.getResultUrl());
        paymentGatewayRequest.setItemName(invoice.getInvoiceNumber() + ":" + invoice.getPeriodBilled());
        paymentGatewayRequest.setItemDescription(invoice.getInvoiceNumber() + ":" + invoice.getPeriodBilled());
        paymentGatewayRequest.setCurrencyCode(invoice.getCurrency().getCode());
        paymentGatewayRequest.setFirstName(member.getFirstName());
        paymentGatewayRequest.setLastName(member.getSurname());
        paymentGatewayRequest.setMobilePhoneNumber(member.getMobileNumber());
        paymentGatewayRequest.setEmail(member.getEmail());
        return paymentGatewayRequest;
    }

    private PaymentGatewayRequest getPaymentGatewayRequest(final Payment payment,
                                                           final Member member) {
        final PaymentGatewayRequest paymentGatewayRequest = new PaymentGatewayRequest();
        paymentGatewayRequest.setOrderReference(payment.getTransactionReference());
        paymentGatewayRequest.setAmount(payment.getAmount());
        paymentGatewayRequest.setReturnUrl(paymentProperties.getMemberReturnUrl());
        paymentGatewayRequest.setResultUrl(paymentProperties.getResultUrl());
        paymentGatewayRequest.setItemName(payment.getPaymentType().name());
        paymentGatewayRequest.setItemDescription(payment.getPaymentType().name());
        paymentGatewayRequest.setCurrencyCode(payment.getCurrency().getCode());
        paymentGatewayRequest.setFirstName(member.getFirstName());
        paymentGatewayRequest.setLastName(member.getSurname());
        paymentGatewayRequest.setMobilePhoneNumber(member.getMobileNumber());
        paymentGatewayRequest.setEmail(member.getEmail());
        return paymentGatewayRequest;
    }

    private PaymentGatewayResponse initiatePaymentGateway(final PaymentGatewayRequest request,
                                                          final Long serviceProviderId,
                                                          final PaymentType paymentType) {
        final ApiCredentials creds = resolveCredentials(serviceProviderId, paymentType);
        return paymentClient.initiateTransaction(creds.getApiKey(), creds.getApiSecret(), request);
    }

    private ApiCredentials resolveCredentials(final Long serviceProviderId, final PaymentType paymentType) {

        if (paymentType == SME_REGISTRATION || SME_SUBSCRIPTION == paymentType) {
            final CouncilIntegrationDetails integrationDetails = integrationDetailsService.getCityCouncilIntegrationDetails();
            if (integrationDetails == null) {
                throw new InvalidParameterException("Failed to initiate the payment. Please contact the system administrator.");
            }
            return new ApiCredentials(integrationDetails.getApiKey(), integrationDetails.getApiSecret());
        }

        if (serviceProviderId == null) {
            throw new InvalidParameterException("Failed to initiate the payment. Please contact the system administrator.");
        }

        return integrationDetailsRepository
                .findByServiceProviderId(serviceProviderId)
                .map(d -> new ApiCredentials(d.getApiKey(), d.getApiSecret()))
                .orElseThrow(() -> new InvalidParameterException("Failed to initiate payment. Please contact the system administrator."));
    }

    private void validateInvoice(final Invoice invoice) {
        if (CANCELLED == invoice.getStatus()) {
            throw new InvalidRequestException("The invoice has been cancelled");
        }

        if (PAID == invoice.getStatus()) {
            throw new InvalidRequestException("The invoice has been payment");
        }

        val payments = findAllPaymentsByInvoiceId(invoice.getId());

        final boolean anyProcessingPayment = payments.stream()
                .anyMatch(paymentResponse -> paymentResponse.getPaymentStatus() == PROCESSING);

        if (anyProcessingPayment) {
            throw new InvalidRequestException("Another payment transaction is still in progress");
        }

    }
}
