package com.invenico.maas.billing.impl;

import com.invenico.maas.billing.clients.PaymentGatewayRequest;
import com.invenico.maas.billing.clients.PaymentGatewayResponse;
import com.invenico.maas.billing.dto.request.MakeRegistrationPaymentRequest;
import com.invenico.maas.billing.dto.request.PayRegistrationExpressPaymentRequest;
import com.invenico.maas.billing.dto.request.PayRegistrationPaymentRequest;
import com.invenico.maas.billing.dto.request.PayRegistrationWrapper;
import com.invenico.maas.billing.dto.response.PaymentProcessingResponse;
import com.invenico.maas.billing.enums.PaymentMethodType;
import com.invenico.maas.billing.enums.PaymentStatus;
import com.invenico.maas.members.enums.PaymentType;
import com.invenico.maas.billing.mappers.PaymentGatewayRequestMapper;
import com.invenico.maas.billing.model.Payment;
import com.invenico.maas.billing.properties.PaymentProperties;
import com.invenico.maas.billing.repository.PaymentRepository;
import com.invenico.maas.billing.service.PaymentGatewayService;
import com.invenico.maas.billing.service.RegistrationPaymentService;
import com.invenico.maas.commons.enums.Parameters;
import com.invenico.maas.commons.exceptions.InvalidRequestException;
import com.invenico.maas.commons.jpa.SystemConfigsRepository;
import com.invenico.maas.members.enums.Currency;
import com.invenico.maas.members.enums.SmeStatus;
import com.invenico.maas.members.model.Member;
import com.invenico.maas.members.model.SmeMember;
import com.invenico.maas.members.service.MemberService;
import com.invenico.maas.members.service.SmeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static com.invenico.maas.members.enums.PaymentType.MEMBER_REGISTRATION;
import static com.invenico.maas.members.enums.PaymentType.SME_REGISTRATION;
import static com.invenico.maas.commons.BeanValidator.validate;
import static com.invenico.maas.members.enums.MemberStatus.PAYMENT_PENDING;

@Slf4j
@Service
@RequiredArgsConstructor
public class RegistrationPaymentServiceImpl implements RegistrationPaymentService {

    private final PaymentRepository paymentRepository;

    private final MemberService memberService;

    private final PaymentProperties paymentProperties;

    private final SmeService smeService;

    private final SystemConfigsRepository systemConfigsRepository;

    private final PaymentGatewayService paymentGatewayService;

    private final PaymentGatewayRequestMapper paymentGatewayRequestMapper;

    @Override
    @Transactional
    public PaymentProcessingResponse makeRegistrationPayment(final PayRegistrationPaymentRequest request) {
        validate(request);

        if (SME_REGISTRATION == request.getPaymentType()) {
            return makeSmeRegistrationPayment(request);
        }

        if (MEMBER_REGISTRATION == request.getPaymentType()) {
            return makeMemberRegistrationPayment(request);
        }

        throw new InvalidRequestException("Unsupported payment type");
    }


    @Override
    @Transactional
    public PaymentProcessingResponse makeSmeRegistrationPayment(final MakeRegistrationPaymentRequest request) {
        validate(request);

        final PayRegistrationWrapper payRegistrationWrapper =
                getRegDetailsWrapper(request.getMemberId(), SME_REGISTRATION);

        return processRegistrationPayment(payRegistrationWrapper);
    }

    @Override
    @Transactional
    public PaymentProcessingResponse makeMemberRegistrationPayment(MakeRegistrationPaymentRequest request) {
        validate(request);

        final PayRegistrationWrapper payRegistrationWrapper = getRegDetailsWrapper(request.getMemberId(), MEMBER_REGISTRATION);
        return processRegistrationPayment(payRegistrationWrapper);
    }

    @Override
    public PaymentProcessingResponse makeRegistrationExpressPayment(final PayRegistrationExpressPaymentRequest request) {

        validate(request);

        final PayRegistrationWrapper payRegistrationWrapper =
                getRegDetailsWrapper(request.getMemberId(), request.getPaymentType());

        return processRegistrationExpressPayment(request.getPaymentMethod(), payRegistrationWrapper,
                request.getPaymentMobileNumber());
    }


    private PaymentProcessingResponse processRegistrationPayment(final PayRegistrationWrapper payRegistrationWrapper) {

        final Member member = payRegistrationWrapper.getMember();
        Payment payment = new Payment();
        payment.setMember(member);
        payment.setPaymentDate(LocalDate.now());
        payment.setAmount(payRegistrationWrapper.getFeeAmount());
        payment.setCurrency(payRegistrationWrapper.getFeeCurrency());
        payment.setPaymentType(payRegistrationWrapper.getPaymentType());
        payment.setPaymentStatus(PaymentStatus.PROCESSING);
        payment.setTransactionReference(UUID.randomUUID().toString());
        payment.setServiceProviderId(member.getServiceProvider().getId());
        payment.setAgent(member.getAgent() != null ? member.getAgent() : null);

        if (payRegistrationWrapper.getSmeId() != null) {
            payment.setVendorId(payRegistrationWrapper.getSmeId());
            payment.setVendorName(member.getName());
        }

        final Long serviceProviderId = member.getServiceProvider().getId();
        payment.setServiceProviderId(serviceProviderId);

        payment = paymentRepository.save(payment);

        final PaymentGatewayRequest gatewayRequest = paymentGatewayRequestMapper.toRequest(payment, member,
                paymentProperties);

        try {
            final PaymentGatewayResponse response = paymentGatewayService.initiatePaymentGateway(gatewayRequest,
                    member.getServiceProvider().getId(), payment.getPaymentType());

            payment.setPaymentUrl(response.getPaymentUrl());
            payment.setGatewayTransactionReference(response.getTransactionReference());
            payment.setGatewayResponseMessage(response.getResponseMessage());
            payment.setGatewayResponseCode(response.getResponseCode());
            paymentRepository.save(payment);

            return PaymentProcessingResponse.builder()
                    .transactionReference(gatewayRequest.getOrderReference())
                    .paymentStatus(PaymentStatus.valueOf(response.getStatus()))
                    .gatewayTransactionReference(response.getTransactionReference())
                    .paymentUrl(response.getPaymentUrl())
                    .message(response.getResponseMessage())
                    .build();

        } catch (final Exception e) {
            log.error("Payment gateway error for orderRef {}: {}", gatewayRequest.getOrderReference(), e.getMessage());
            payment.setPaymentStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);

            return PaymentProcessingResponse.builder()
                    .transactionReference(gatewayRequest.getOrderReference())
                    .paymentStatus(PaymentStatus.FAILED)
                    .message(e.getMessage())
                    .build();
        }
    }

    private PaymentProcessingResponse processRegistrationExpressPayment(final PaymentMethodType paymentMethodType,
                                                                        final PayRegistrationWrapper payRegistrationWrapper,
                                                                        final String paymentMobileNumber) {

        final Member member = payRegistrationWrapper.getMember();
        Payment payment = new Payment();
        payment.setMember(member);
        payment.setPaymentDate(LocalDate.now());
        payment.setAmount(payRegistrationWrapper.getFeeAmount());
        payment.setCurrency(payRegistrationWrapper.getFeeCurrency());
        payment.setPaymentType(payRegistrationWrapper.getPaymentType());
        payment.setPaymentStatus(PaymentStatus.PROCESSING);
        payment.setTransactionReference(UUID.randomUUID().toString());
        payment.setServiceProviderId(member.getServiceProvider().getId());
        payment.setAgent(member.getAgent() != null ? member.getAgent() : null);

        if (payRegistrationWrapper.getSmeId() != null) {
            payment.setVendorId(payRegistrationWrapper.getSmeId());
            payment.setVendorName(member.getName());
        }

        final Long serviceProviderId = member.getServiceProvider().getId();
        payment.setServiceProviderId(serviceProviderId);

        payment = paymentRepository.save(payment);

        final PaymentGatewayRequest gatewayRequest = paymentGatewayRequestMapper.toRequest(payment, member,
                paymentProperties);
        gatewayRequest.setPaymentMobileNumber(paymentMobileNumber);

        try {
            final PaymentGatewayResponse response = paymentGatewayService.initiateExpressPayment(paymentMethodType,
                    gatewayRequest, serviceProviderId, payment.getPaymentType());

            payment.setPaymentUrl(response.getPaymentUrl());
            payment.setGatewayTransactionReference(response.getTransactionReference());
            payment.setGatewayResponseMessage(response.getResponseMessage());
            payment.setGatewayResponseCode(response.getResponseCode());
            paymentRepository.save(payment);

            return PaymentProcessingResponse.builder()
                    .transactionReference(gatewayRequest.getOrderReference())
                    .paymentStatus(PaymentStatus.valueOf(response.getStatus()))
                    .gatewayTransactionReference(response.getTransactionReference())
                    .paymentUrl(response.getPaymentUrl())
                    .message(response.getResponseMessage())
                    .build();

        } catch (final Exception e) {
            log.error("Payment gateway error for orderRef {}: {}", gatewayRequest.getOrderReference(), e.getMessage());
            payment.setPaymentStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);

            return PaymentProcessingResponse.builder()
                    .transactionReference(gatewayRequest.getOrderReference())
                    .paymentStatus(PaymentStatus.FAILED)
                    .message(e.getMessage())
                    .build();
        }
    }


    private PayRegistrationWrapper getRegDetailsWrapper(final Long memberId, final PaymentType paymentType) {

        final PayRegistrationWrapper wrapper = new PayRegistrationWrapper();

        switch (paymentType) {
            case SME_REGISTRATION -> {
                final BigDecimal fee = getFee(Parameters.SME_REGISTRATION_FEE, "10");
                final Currency currency = getCurrency(Parameters.SME_REGISTRATION_CURRENCY);

                final SmeMember smeMember = smeService.findByMemberId(memberId);
                if (smeMember.getVendorStatus() != SmeStatus.PAYMENT_PENDING) {
                    throw new InvalidRequestException(String.format(
                            "SME %s in status %s cannot make registration payment",
                            smeMember.getId(), smeMember.getVendorStatus()));
                }

                wrapper.setFeeAmount(fee);
                wrapper.setFeeCurrency(currency);
                wrapper.setMember(smeMember.getMember());
                wrapper.setSmeId(smeMember.getId());
            }

            case MEMBER_REGISTRATION -> {
                final BigDecimal fee = getFee(Parameters.MEMBER_REGISTRATION_FEE, "1");
                final Currency currency = getCurrency(Parameters.MEMBER_REGISTRATION_CURRENCY);

                final Member member = memberService.findById(memberId);
                if (member.getStatus() != PAYMENT_PENDING) {
                    throw new InvalidRequestException(String.format(
                            "Membership in status %s cannot make registration payment",
                            member.getStatus()));
                }

                wrapper.setFeeAmount(fee);
                wrapper.setFeeCurrency(currency);
                wrapper.setMember(member);
            }

            default -> throw new InvalidRequestException(
                    String.format("Unsupported payment type: %s", paymentType)
            );
        }

        wrapper.setPaymentType(paymentType);
        return wrapper;
    }

    private BigDecimal getFee(Parameters feeParam, String defaultValue) {
        return systemConfigsRepository.findValueByParameter(feeParam)
                .map(BigDecimal::new)
                .orElse(new BigDecimal(defaultValue));
    }

    private Currency getCurrency(Parameters currencyParam) {
        return Currency.valueOf(
                systemConfigsRepository.findValueByParameter(currencyParam)
                        .orElse("USD")
        );
    }



}
