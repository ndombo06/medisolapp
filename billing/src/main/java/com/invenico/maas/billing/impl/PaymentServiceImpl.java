package com.invenico.maas.billing.impl;

import com.invenico.maas.billing.clients.PaymentClient;
import com.invenico.maas.billing.clients.PaymentGatewayRequest;
import com.invenico.maas.billing.clients.PaymentGatewayResponse;
import com.invenico.maas.billing.dto.request.MakeInvoicePaymentRequest;
import com.invenico.maas.billing.dto.request.MakeRegistrationPaymentRequest;
import com.invenico.maas.billing.dto.response.*;
import com.invenico.maas.billing.enums.PaymentMethod;
import com.invenico.maas.billing.enums.PaymentStatus;
import com.invenico.maas.billing.enums.PaymentType;
import com.invenico.maas.billing.mappers.PaymentMapper;
import com.invenico.maas.billing.model.Invoice;
import com.invenico.maas.billing.model.Payment;
import com.invenico.maas.billing.properties.PaymentProperties;
import com.invenico.maas.billing.repository.IntegrationDetailsRepository;
import com.invenico.maas.billing.repository.PaymentRepository;
import com.invenico.maas.billing.service.InvoiceService;
import com.invenico.maas.billing.service.PaymentService;
import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.members.dto.response.VendorResponse;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.enums.MemberStatus;
import com.invenico.maas.members.enums.Parameters;
import com.invenico.maas.members.enums.VendorStatus;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.Vendor;
import com.invenico.maas.members.repository.SystemConfigsRepository;
import com.invenico.maas.members.service.MemberService;
import com.invenico.maas.members.service.VendorService;
import com.invenico.maas.usermanager.model.SystemGroups;
import com.invenico.maas.usermanager.model.User;
import com.invenico.maas.usermanager.service.UserService;
import com.invenico.maas.usermanager.utils.AuthenticatedUserUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.invenico.maas.billing.enums.InvoiceStatus.*;
import static com.invenico.maas.billing.enums.InvoiceStatus.CANCELLED;
import static com.invenico.maas.billing.enums.InvoiceStatus.PAID;
import static com.invenico.maas.billing.enums.PaymentStatus.*;
import static com.invenico.maas.commons.BeanValidator.validate;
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

    private final VendorService vendorService;

    private final UserService userService;

    private final SystemConfigsRepository systemConfigsRepository;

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
    public PaymentProcessingResponse makeInvoicePayment(MakeInvoicePaymentRequest request) {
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
    public PaymentProcessingResponse makeSmeRegistrationPayment(MakeRegistrationPaymentRequest request) {
        validate(request);

        final Vendor vendor = vendorService.findByMemberId(request.getMemberId());
        if (vendor.getVendorStatus() != VendorStatus.PAYMENT_PENDING) {
            throw new InvalidRequestException(String.format(
                    "SME %s in status %s cannot make registration payment",
                    vendor.getId(), vendor.getVendorStatus()));
        }

        final Member member = vendor.getMember();

        final String fee = systemConfigsRepository.findValueByParameter(Parameters.SME_REGISTRATION_FEE)
                .orElse("10");
        final String currency = systemConfigsRepository.findValueByParameter(Parameters.SME_REGISTRATION_CURRENCY).orElse("USD");

        return processRegistrationPayment(member, fee, currency, PaymentType.VENDOR_REGISTRATION, vendor.getId());
    }

    @Override
    @Transactional
    public PaymentProcessingResponse makeMemberRegistrationPayment(MakeRegistrationPaymentRequest request) {
        validate(request);

        final Member member = memberService.findById(request.getMemberId());
        if (member.getStatus() != MemberStatus.PAYMENT_PENDING) {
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
    public RegistrationFeeResponse findRegistrationFee() {

        String username = authenticatedUserUtil.getUsername();

        final User user = userService.findByUsername(username);

        final String groupName = user.getGroup().getName();

        final RegistrationFeeResponse response =new RegistrationFeeResponse();

        final String fee;
        final String currency;
        if (SystemGroups.MEMBER.name().equals(groupName)){
            fee = systemConfigsRepository.findValueByParameter(Parameters.MEMBER_REGISTRATION_FEE)
                    .orElse("1");
            currency = systemConfigsRepository.findValueByParameter(Parameters.MEMBER_REGISTRATION_CURRENCY)
                    .orElse("USD");

        } else {
            fee = systemConfigsRepository.findValueByParameter(Parameters.SME_REGISTRATION_FEE)
                    .orElse("10");
            currency = systemConfigsRepository.findValueByParameter(Parameters.SME_REGISTRATION_CURRENCY)
                    .orElse("USD");
        }
        response.setAmount(new BigDecimal(fee));
        response.setCurrency(Currency.valueOf(currency));

        return response;
    }

    private PaymentProcessingResponse processRegistrationPayment(
            final Member member, final String fee, final String currency, final PaymentType paymentType,
            final String vendorId) {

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

        if (vendorId != null) {
            payment.setVendorId(vendorId);
            payment.setVendorName(member.getName());
        }

        payment = paymentRepository.save(payment);

        final PaymentGatewayRequest gatewayRequest = getPaymentGatewayRequest(payment, member);

        try {
            final PaymentGatewayResponse response = initiatePaymentGateway(gatewayRequest, member.getServiceProvider().getId());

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
    public void processPaymentResponse(final PaymentStatusResponse response) {
        log.info("→ Processing payment response: {}", response);
        processPaymentResponse(response, response.getOrderReference());
    }

    @Override
    @Transactional
    public void processPaymentResponse(PaymentStatusResponse response, String transactionReference) {

        final Payment payment = paymentRepository.findByTransactionReference(transactionReference)
                .orElseThrow(() -> new RecordNotFoundException(
                        "Payment not found for reference: " + response.getOrderReference()
                ));

        final PaymentStatus newStatus = getPaymentStatus(response, payment);

        payment.setGatewayTransactionStatus(response.getStatus());
        payment.setGatewayTransactionReference(response.getReference());
        payment.setPaymentStatus(newStatus);
        paymentRepository.save(payment);

        final Invoice invoice = payment.getInvoice();
        if (invoice != null) {
            if (newStatus == SUCCESS) {
                invoice.setStatus(PAID);
                resetVisitsForMemberAndDependents(payment.getMember());
            } else {
                invoice.setStatus(PAYMENT_FAILED);
            }
            invoiceService.save(invoice);
        }

        if (PaymentType.MEMBER_REGISTRATION.equals(payment.getPaymentType())
                && payment.getPaymentStatus() == SUCCESS) {
            final Member member = payment.getMember();
            member.setStatus(MemberStatus.ACTIVE);
            memberService.save(member);
        }

        if (PaymentType.VENDOR_REGISTRATION.equals(payment.getPaymentType())) {
            Optional.ofNullable(payment.getVendorId())
                    .map(vendorService::getVendorById)
                    .ifPresent(vendor -> updateVendorStatus(vendor, newStatus));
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
    public Page<Payment> findAllPendingPayments(PageRequest pageRequest) {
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
        payment.setPaymentType(PaymentType.MEMBER_SUBSCRIPTION);
        payment.setTransactionReference(UUID.randomUUID().toString());

        final Long serviceProviderId = member.getServiceProvider().getId();

        payment.setServiceProviderId(serviceProviderId);

        payment = paymentRepository.save(payment);

        final PaymentGatewayRequest paymentGatewayRequest = getPaymentGatewayRequest(payment, invoice, member);

        try {
            final PaymentGatewayResponse response = initiatePaymentGateway(paymentGatewayRequest, serviceProviderId);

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

    private void resetVisitsForMemberAndDependents(final Member member) {
        if (member == null) {
            return;
        }

        final int limit = member.getPlan().getVisitLimit();
        member.setRemainingVisits(limit);

        final List<Member> dependents = memberService.findAllDependentsByMemberId(member.getId());
        dependents.forEach(dep -> dep.setRemainingVisits(limit));

        memberService.saveAll(dependents);
        memberService.save(member);
    }

    private void updateVendorStatus(final VendorResponse vendor, final PaymentStatus paymentStatus) {
        final VendorStatus targetStatus = (paymentStatus == PaymentStatus.SUCCESS)
                ? VendorStatus.PENDING_APPROVAL
                : VendorStatus.PAYMENT_PENDING;
        vendorService.updateVendorStatus(vendor.getId(), targetStatus);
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
                                                           final Member vendor) {
        final PaymentGatewayRequest paymentGatewayRequest = new PaymentGatewayRequest();
        paymentGatewayRequest.setOrderReference(payment.getTransactionReference());
        paymentGatewayRequest.setAmount(payment.getAmount());
        paymentGatewayRequest.setReturnUrl(paymentProperties.getMemberReturnUrl());
        paymentGatewayRequest.setResultUrl(paymentProperties.getResultUrl());
        paymentGatewayRequest.setItemName(payment.getPaymentType().name());
        paymentGatewayRequest.setItemDescription(payment.getPaymentType().name());
        paymentGatewayRequest.setCurrencyCode(payment.getCurrency().getCode());
        paymentGatewayRequest.setFirstName(vendor.getFirstName());
        paymentGatewayRequest.setLastName(vendor.getSurname());
        paymentGatewayRequest.setMobilePhoneNumber(vendor.getMobileNumber());
        paymentGatewayRequest.setEmail(vendor.getEmail());
        return paymentGatewayRequest;
    }

    private PaymentGatewayResponse initiatePaymentGateway(final PaymentGatewayRequest request, final Long serviceProviderId) {

        final ApiCredentials creds = resolveCredentials(serviceProviderId);
        return paymentClient.initiateTransaction(creds.getApiKey(), creds.getApiSecret(), request);
    }

    private ApiCredentials resolveCredentials(final Long serviceProviderId) {
        if (serviceProviderId == null) {
            return paymentProperties.toCredentials();
        }

        return integrationDetailsRepository
                .findByServiceProviderId(serviceProviderId)
                .map(d -> new ApiCredentials(d.getApiKey(), d.getApiSecret()))
                .orElseGet(() -> {
                    log.warn("No IntegrationDetails for serviceProviderId={}, falling back to default credentials",
                            serviceProviderId);
                    return paymentProperties.toCredentials();
                });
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
