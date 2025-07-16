package com.invenico.maas.billing.impl;

import com.invenico.maas.billing.clients.PaymentClient;
import com.invenico.maas.billing.clients.PaymentGatewayRequest;
import com.invenico.maas.billing.clients.PaymentGatewayResponse;
import com.invenico.maas.billing.dto.request.MakeInvoicePaymentRequest;
import com.invenico.maas.billing.dto.request.MakeVendorInvoicePaymentRequest;
import com.invenico.maas.billing.dto.request.MakeVendorRegistrationPaymentRequest;
import com.invenico.maas.billing.dto.response.ApiCredentials;
import com.invenico.maas.billing.dto.response.PaymentProcessingResponse;
import com.invenico.maas.billing.dto.response.PaymentResponse;
import com.invenico.maas.billing.dto.response.PaymentStatusResponse;
import com.invenico.maas.billing.enums.InvoiceStatus;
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
import com.invenico.maas.members.enums.VendorStatus;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.service.MemberService;
import com.invenico.maas.members.service.VendorService;
import com.invenico.maas.usermanager.model.User;
import com.invenico.maas.usermanager.service.UserService;
import com.invenico.maas.usermanager.utils.AuthenticatedUserUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.invenico.maas.billing.enums.InvoiceStatus.*;
import static com.invenico.maas.billing.enums.PaymentStatus.PROCESSING;
import static com.invenico.maas.billing.enums.PaymentStatus.SUCCESS;
import static com.invenico.maas.commons.BeanValidator.validate;
import static java.util.Objects.nonNull;
import static org.apache.commons.collections.CollectionUtils.isEmpty;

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

    private static final BigDecimal REGISTRATION_FEE = BigDecimal.valueOf(10);

    private static final Currency CURRENCY = Currency.USD;

    private static final String REG_DESCRIPTION = "Registration fee";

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

        Invoice invoice = invoiceService.findInvoice(request.getInvoiceId());
        validateInvoice(invoice, request.getAmount());

        val member = invoice.getMember();

        invoice = invoiceService.save(invoice);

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

        payment = paymentRepository.save(payment);

        final PaymentGatewayRequest paymentGatewayRequest =
                getPaymentGatewayRequest(request, payment, invoice, member);

        try {
            final PaymentGatewayResponse response =
                    initiatePaymentGateway(paymentGatewayRequest, member.getServiceProvider().getId());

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
    public Page<PaymentResponse> findAllMemberPayments(final PageRequest pageRequest) {
        final String memberNumber = authenticatedUserUtil.getUsername();
        return paymentRepository.findAllByMemberMemberNumber(memberNumber, pageRequest)
                .map(paymentMapper::map);
    }

    @Override
    public PaymentProcessingResponse makeRegistrationPayment(MakeVendorRegistrationPaymentRequest request) {
        validate(request);

        final VendorResponse vendor = vendorService.getVendorById(request.getVendorId());
        if (vendor.getVendorStatus() != VendorStatus.PAYMENT_PENDING) {
            String err = String.format("Vendor %s in status %s cannot make registration payment",
                    vendor.getId(), vendor.getVendorStatus());
            throw new InvalidRequestException(err);
        }
        Payment payment = new Payment();
        payment.setPaymentDate(LocalDate.now());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setAmount(REGISTRATION_FEE);
        payment.setVendorId(vendor.getId());
        payment.setVendorName(vendor.getFirstName() + " " + vendor.getLastName());
        payment.setCurrency(CURRENCY);
        payment.setPaymentType(PaymentType.VENDOR_REGISTRATION);
        payment.setPaymentStatus(PaymentStatus.PROCESSING);
        payment.setTransactionReference(UUID.randomUUID().toString());

        payment = paymentRepository.save(payment);

        final PaymentGatewayRequest paymentGatewayRequest = getPaymentGatewayRequest(payment, vendor);

        try {
            final PaymentGatewayResponse response = initiatePaymentGateway(paymentGatewayRequest, null);
            payment.setPaymentUrl(response.getPaymentUrl());
            payment.setGatewayTransactionReference(response.getTransactionReference());
            payment.setGatewayResponseMessage(response.getResponseMessage());
            payment.setGatewayResponseCode(response.getResponseCode());
            paymentRepository.save(payment);

            return PaymentProcessingResponse.builder()
                    .transactionReference(paymentGatewayRequest.getOrderReference())
                    .paymentStatus(PaymentStatus.PROCESSING)
                    .gatewayTransactionReference(response.getTransactionReference())
                    .paymentUrl(response.getPaymentUrl())
                    .build();

        } catch (Exception e) {
            log.error("Payment gateway error for orderRef {}: {}", paymentGatewayRequest.getOrderReference(), e.getMessage());
            payment.setPaymentStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);
            return PaymentProcessingResponse.builder()
                    .transactionReference(paymentGatewayRequest.getOrderReference())
                    .paymentStatus(PaymentStatus.FAILED)
                    .build();
        }
    }

    @Override
    public Page<PaymentResponse> findServiceProviderPayments(int page, int size, String memberNumber) {
        final String username = authenticatedUserUtil.getUsername();
        final User user = userService.findByUsername(username);
        final PageRequest pageRequest = PageRequest.of(page, size);

        if (nonNull(memberNumber)) {
            return paymentRepository.findAllByServiceProviderIdAndMemberMemberNumber(user.getServiceProviderId(),
                    memberNumber, pageRequest).map(paymentMapper::map);
        }

        return paymentRepository.findAllByServiceProviderId(user.getServiceProviderId(), pageRequest)
                .map(paymentMapper::map);
    }

    @Override
    public PaymentProcessingResponse payVendorInvoice(MakeVendorInvoicePaymentRequest request) {
        validate(request);

        Invoice invoice = invoiceService.findInvoice(request.getInvoiceId());
        validateInvoice(invoice, request.getAmount());

        final VendorResponse vendor = vendorService.getVendorById(request.getVendorId());

        invoice = invoiceService.save(invoice);

        Payment payment = new Payment();
        payment.setPaymentDate(LocalDate.now());
        payment.setPaymentMethod(PaymentMethod.ONLINE_PAYMENT);
        payment.setAmount(invoice.getTotal());
        payment.setVendorId(vendor.getId());
        payment.setCurrency(invoice.getCurrency());
        payment.setInvoice(invoice);
        payment.setPaymentStatus(PaymentStatus.PROCESSING);
        payment.setPaymentType(PaymentType.VENDOR_SUBSCRIPTION);
        payment.setTransactionReference(UUID.randomUUID().toString());

        payment = paymentRepository.save(payment);

        final PaymentGatewayRequest paymentGatewayRequest = getPaymentGatewayRequest(payment, vendor);


        try {
            final PaymentGatewayResponse response = initiatePaymentGateway(paymentGatewayRequest, null);
            payment.setPaymentUrl(response.getPaymentUrl());
            payment.setGatewayTransactionReference(response.getTransactionReference());
            payment.setGatewayResponseMessage(response.getResponseMessage());
            payment.setGatewayResponseCode(response.getResponseCode());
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
    public void processPaymentResponse(final PaymentStatusResponse response) {
        log.info("→ Processing payment response: {}", response);

        final Payment payment = paymentRepository.findByTransactionReference(response.getOrderReference())
                .orElseThrow(() -> new RecordNotFoundException(
                        "Payment not found for reference: " + response.getOrderReference()
                ));

        processPaymentResponse(response, payment);
    }

    @Override
    public void processPaymentResponse(PaymentStatusResponse response, Payment payment) {
        final PaymentStatus newStatus = "SUCCESS".equalsIgnoreCase(response.getStatus())
                ? PaymentStatus.SUCCESS : PaymentStatus.FAILED;

        payment.setGatewayTransactionStatus(response.getStatus());
        payment.setGatewayTransactionReference(response.getReference());
        payment.setPaymentStatus(newStatus);
        paymentRepository.save(payment);

        final Invoice invoice = payment.getInvoice();
        if (invoice != null) {
            updateInvoice(invoice, newStatus);
            resetVisitsForMemberAndDependents(payment.getMember());
        }

        Optional.ofNullable(payment.getVendorId())
                .map(vendorService::getVendorById)
                .ifPresent(vendor -> updateVendorStatus(vendor, newStatus));
    }

    @Override
    public Page<Payment> findAllPendingPayments(PageRequest pageRequest) {
        return paymentRepository.findAllByPaymentStatusIsIn(List.of(PROCESSING), pageRequest);
    }

    private void updateInvoice(final Invoice invoice, final PaymentStatus status) {
        if (status == PaymentStatus.FAILED) {
            invoice.setStatus(InvoiceStatus.PAYMENT_FAILED);
            invoiceService.save(invoice);
        }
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


    private PaymentGatewayRequest getPaymentGatewayRequest(final MakeInvoicePaymentRequest request,
                                                           final Payment payment, final Invoice invoice,
                                                           final Member member) {
        log.info("---> Result url: {}", paymentProperties.getResultUrl());
        final PaymentGatewayRequest paymentGatewayRequest = new PaymentGatewayRequest();
        paymentGatewayRequest.setOrderReference(payment.getTransactionReference());
        paymentGatewayRequest.setAmount(request.getAmount());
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
                                                           final VendorResponse vendor) {
        final PaymentGatewayRequest paymentGatewayRequest = new PaymentGatewayRequest();
        paymentGatewayRequest.setOrderReference(payment.getTransactionReference());
        paymentGatewayRequest.setAmount(payment.getAmount());
        paymentGatewayRequest.setReturnUrl(paymentProperties.getMemberReturnUrl());
        paymentGatewayRequest.setResultUrl(paymentProperties.getResultUrl());
        paymentGatewayRequest.setItemName(REG_DESCRIPTION);
        paymentGatewayRequest.setItemDescription(REG_DESCRIPTION);
        paymentGatewayRequest.setCurrencyCode(payment.getCurrency().getCode());
        paymentGatewayRequest.setFirstName(vendor.getFirstName());
        paymentGatewayRequest.setLastName(vendor.getLastName());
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

    private void validateInvoice(Invoice invoice, BigDecimal amount) {
        if (CANCELLED == invoice.getStatus()) {
            throw new InvalidRequestException("The invoice has been cancelled");
        }

        if (PAID == invoice.getStatus()) {
            throw new InvalidRequestException("The invoice has been payment");
        }

        //TODO handle differences in currencies
        BigDecimal totalPaidAmount = BigDecimal.ZERO;

        val payments = findAllPaymentsByInvoiceId(invoice.getId());

        final boolean anyProcessingPayment = payments.stream()
                .anyMatch(paymentResponse -> paymentResponse.getPaymentStatus() == PROCESSING);

        if (anyProcessingPayment) {
            throw new InvalidRequestException("Another payment transaction is still in progress");
        }

        if (!isEmpty(payments)) {
            totalPaidAmount = payments.stream()
                    .filter(paymentResponse -> paymentResponse.getPaymentStatus() == SUCCESS)
                    .map(PaymentResponse::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        val newTotalAmount = totalPaidAmount.add(amount);
        if (newTotalAmount.compareTo(invoice.getTotal()) > 0) {
            throw new InvalidRequestException("Total paid amount exceed expected amount of : " + invoice.getTotal());
        }

        if (newTotalAmount.compareTo(invoice.getTotal()) == 0) {
            invoice.setStatus(PAID);
        }

        if (newTotalAmount.compareTo(invoice.getTotal()) < 0) {
            invoice.setStatus(PARTIALLY_PAID);
        }
    }
}
